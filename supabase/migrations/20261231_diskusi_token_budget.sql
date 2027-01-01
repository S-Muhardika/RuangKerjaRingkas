create table if not exists public.ai_token_daily (
  day date not null,
  subject text not null,
  user_id uuid references auth.users (id) on delete cascade,
  tokens bigint not null default 0,
  primary key (day, subject)
);

create index if not exists ai_token_daily_user_id_idx on public.ai_token_daily (user_id);

alter table public.ai_token_daily enable row level security;

revoke all on table public.ai_token_daily from anon, authenticated;

create or replace function public.reserve_ai_tokens(
  p_day date, p_user_id uuid, p_device_id text, p_amount bigint, p_cap bigint
) returns boolean
language plpgsql
set search_path to ''
as $$
declare
  v_user text := 'u:' || p_user_id::text;
  v_device text := 'd:' || p_device_id;
  v_used bigint;
begin
  insert into public.ai_token_daily (day, subject, user_id)
  values (p_day, v_user, p_user_id), (p_day, v_device, null)
  on conflict (day, subject) do nothing;

  select max(locked.tokens) into v_used
  from (
    select t.tokens from public.ai_token_daily t
    where t.day = p_day and t.subject in (v_user, v_device)
    order by t.subject
    for update
  ) as locked;

  if v_used >= p_cap then
    return false;
  end if;

  update public.ai_token_daily t
  set tokens = t.tokens + greatest(p_amount, 0)
  where t.day = p_day and t.subject in (v_user, v_device);

  return true;
end;
$$;

create or replace function public.adjust_ai_tokens(
  p_day date, p_user_id uuid, p_device_id text, p_delta bigint
) returns void
language sql
set search_path to ''
as $$
  update public.ai_token_daily t
  set tokens = greatest(t.tokens + p_delta, 0)
  where t.day = p_day and t.subject in ('u:' || p_user_id::text, 'd:' || p_device_id);
$$;

revoke all on function public.reserve_ai_tokens(date, uuid, text, bigint, bigint) from public, anon, authenticated;
revoke all on function public.adjust_ai_tokens(date, uuid, text, bigint) from public, anon, authenticated;
grant execute on function public.reserve_ai_tokens(date, uuid, text, bigint, bigint) to service_role;
grant execute on function public.adjust_ai_tokens(date, uuid, text, bigint) to service_role;
grant select, insert, update, delete on table public.ai_token_daily to service_role;

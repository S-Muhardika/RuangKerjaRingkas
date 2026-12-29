package com.ruangkerja.companion.util

import kotlinx.serialization.json.Json

internal val AppJson = Json { ignoreUnknownKeys = true }

internal val AppJsonPretty = Json { ignoreUnknownKeys = true; prettyPrint = true }

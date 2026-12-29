package com.ruangkerja.companion.data.db

import java.util.UUID

data class MindMapNode(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val category: String = "",
    val children: List<MindMapNode> = emptyList(),
    val ordered: Boolean = false,
    val relation: String = "",
    val note: String = ""
)

data class MindMapLink(val from: String, val to: String, val relation: String = "")

data class MindMapData(val root: MindMapNode, val links: List<MindMapLink> = emptyList())

package com.illustar0.teishucan.domain

import kotlinx.serialization.Serializable

@Serializable
data class ClassroomBuildingPreferences(
    val order: List<Long> = emptyList(),
    val hidden: Set<Long> = emptySet(),
) {
    /** 未设置顺序时沿用输入顺序；教务新增加的楼栋按原顺序接在末尾。 */
    fun <T> ordered(items: List<T>, buildingId: (T) -> Long): List<T> {
        if (order.isEmpty()) return items
        val ranks = order.withIndex().associate { it.value to it.index }
        return items.sortedBy { ranks[buildingId(it)] ?: Int.MAX_VALUE }
    }

    fun <T> visible(items: List<T>, buildingId: (T) -> Long): List<T> =
        ordered(if (hidden.isEmpty()) items else items.filterNot { buildingId(it) in hidden }, buildingId)

    fun move(buildings: List<ClassroomBuilding>, from: Long, to: Long): ClassroomBuildingPreferences {
        if (from == to || from in hidden || to in hidden) return this
        val ids = ordered(buildings, ClassroomBuilding::id).map { it.id }.toMutableList()
        val start = ids.indexOf(from)
        val end = ids.indexOf(to)
        if (start < 0 || end < 0) return this
        ids.add(end, ids.removeAt(start))
        return copy(order = ids)
    }

    fun removeHiddenSelections(filter: ClassroomFilter): ClassroomFilter =
        if (filter.buildingIds.any { it in hidden }) filter.copy(buildingIds = filter.buildingIds - hidden) else filter
}

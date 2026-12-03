package com.illustar0.teishucan.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClassroomBuildingPreferencesTest {
    private val buildings = listOf(
        ClassroomBuilding(10, "一教", 1),
        ClassroomBuilding(20, "二教", 1),
        ClassroomBuilding(30, "一教", 2),
    )

    @Test
    fun dragInEitherDirectionUsesIdsAndPreservesUnmovedBuildings() {
        val initial = ClassroomBuildingPreferences()
        assertEquals(buildings, initial.visible(buildings, ClassroomBuilding::id))
        val moved = initial.move(buildings, from = 30, to = 10)
        assertEquals(listOf(30L, 10L, 20L), moved.order)
        assertEquals(listOf(10L, 20L, 30L), moved.move(buildings, from = 30, to = 20).order)
    }

    @Test
    fun restoredBuildingReturnsToItsPlaceAndNewBuildingsFollowKnownOnes() {
        val saved = ClassroomBuildingPreferences(order = listOf(30, 99, 10, 20), hidden = setOf(10))
        val refreshed = listOf(ClassroomBuilding(40, "新楼", 1)) + buildings
        assertEquals(listOf(30L, 20L, 40L), saved.visible(refreshed, ClassroomBuilding::id).map { it.id })
        val restored = saved.copy(hidden = emptySet())
        assertEquals(listOf(30L, 10L, 20L, 40L), restored.visible(refreshed, ClassroomBuilding::id).map { it.id })
    }

    @Test
    fun hidingSelectedBuildingsKeepsOtherFilterFieldsAndAllowsHidingEverything() {
        val filter = ClassroomFilter(campusId = 1, buildingIds = setOf(10, 20), floors = setOf(2), minSeats = 50)
        val someHidden = ClassroomBuildingPreferences(hidden = setOf(10))
        assertEquals(filter.copy(buildingIds = setOf(20)), someHidden.removeHiddenSelections(filter))
        val allHidden = someHidden.copy(hidden = buildings.map { it.id }.toSet())
        assertEquals(filter.copy(buildingIds = emptySet()), allHidden.removeHiddenSelections(filter))
        assertTrue(allHidden.visible(buildings, ClassroomBuilding::id).isEmpty())
    }
}

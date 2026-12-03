package com.illustar0.teishucan.ui.classrooms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.illustar0.teishucan.domain.ClassroomBuilding
import com.illustar0.teishucan.domain.ClassroomBuildingPreferences
import com.illustar0.teishucan.domain.ClassroomCatalogData
import com.illustar0.teishucan.resources.Res
import com.illustar0.teishucan.resources.classrooms_building_drag
import com.illustar0.teishucan.resources.classrooms_building_hide
import com.illustar0.teishucan.resources.classrooms_building_move_down
import com.illustar0.teishucan.resources.classrooms_building_move_up
import com.illustar0.teishucan.resources.classrooms_building_restore
import com.illustar0.teishucan.resources.classrooms_buildings_hidden
import com.illustar0.teishucan.resources.classrooms_buildings_visible
import com.illustar0.teishucan.ui.component.sheetContentMaxHeight
import com.illustar0.teishucan.ui.theme.CardSpacing
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.icon.extended.Remove
import top.yukonga.miuix.kmp.icon.extended.Sort
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun ClassroomBuildingEditor(
    catalog: ClassroomCatalogData?,
    preferences: ClassroomBuildingPreferences,
    onChange: (ClassroomBuildingPreferences) -> Unit,
) {
    val buildings = catalog?.buildings.orEmpty()
    val (hidden, visible) = remember(buildings, preferences) {
        preferences.ordered(buildings, ClassroomBuilding::id).partition { it.id in preferences.hidden }
    }
    val campuses = remember(catalog) { catalog?.campuses.orEmpty().associate { it.id to it.name } }
    val listState = rememberLazyListState()
    val dragState = rememberReorderableLazyListState(listState) { from, to ->
        onChange(preferences.move(buildings, from.key as Long, to.key as Long))
    }
    val moveUp = stringResource(Res.string.classrooms_building_move_up)
    val moveDown = stringResource(Res.string.classrooms_building_move_down)
    LazyColumn(
        state = listState,
        modifier = Modifier.sheetContentMaxHeight().fillMaxWidth().navigationBarsPadding().padding(bottom = CardSpacing),
    ) {
        item(key = "visible") { SmallTitle(text = stringResource(Res.string.classrooms_buildings_visible)) }
        itemsIndexed(visible, key = { _, building -> building.id }) { index, building ->
            ReorderableItem(dragState, key = building.id) {
                BuildingRow(
                    building = building,
                    campus = campuses[building.campusId],
                    hidden = false,
                    onToggle = { onChange(preferences.copy(hidden = preferences.hidden + building.id)) },
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).draggableHandle().semantics {
                            customActions = buildList {
                                fun addMove(label: String, target: ClassroomBuilding?) {
                                    if (target != null) add(CustomAccessibilityAction(label) {
                                        onChange(preferences.move(buildings, building.id, target.id))
                                        true
                                    })
                                }
                                addMove(moveUp, visible.getOrNull(index - 1))
                                addMove(moveDown, visible.getOrNull(index + 1))
                            }
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(MiuixIcons.Sort, stringResource(Res.string.classrooms_building_drag, building.name))
                    }
                }
            }
        }
        if (hidden.isNotEmpty()) {
            item(key = "hidden") { SmallTitle(text = stringResource(Res.string.classrooms_buildings_hidden)) }
            items(hidden, key = { it.id }) { building ->
                BuildingRow(
                    building = building,
                    campus = campuses[building.campusId],
                    hidden = true,
                    onToggle = { onChange(preferences.copy(hidden = preferences.hidden - building.id)) },
                )
            }
        }
    }
}

@Composable
private fun BuildingRow(
    building: ClassroomBuilding,
    campus: String?,
    hidden: Boolean,
    onToggle: () -> Unit,
    dragHandle: @Composable () -> Unit = {},
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.secondaryContainer),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (hidden) MiuixIcons.Add else MiuixIcons.Remove,
                    contentDescription = stringResource(
                        if (hidden) Res.string.classrooms_building_restore else Res.string.classrooms_building_hide,
                        building.name,
                    ),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = building.name, style = MiuixTheme.textStyles.body1)
                if (!campus.isNullOrBlank()) {
                    Text(text = campus, style = MiuixTheme.textStyles.footnote1)
                }
            }
            dragHandle()
        }
    }
}

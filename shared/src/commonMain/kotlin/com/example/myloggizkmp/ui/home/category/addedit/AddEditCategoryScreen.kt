package com.example.myloggizkmp.ui.home.category.addedit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.domain.model.predefinedColors
import com.example.myloggizkmp.domain.model.predefinedIcons
import com.example.myloggizkmp.ui.components.AppTextField
import com.example.myloggizkmp.ui.components.PrimaryButton
import com.example.myloggizkmp.ui.components.parseHexColor
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditCategoryScreen(vm: AddEditCategoryViewModel) {
    val strings = LocalStrings.current
    val navigator = LocalNavigator.current
    val state by vm.state.collectAsState()

    LaunchedEffect(vm.navigateBack) {
        vm.navigateBack.collectLatest { navigator.goBack() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditMode) strings.editCategory else strings.addCategory) },
                navigationIcon = {
                    TextButton(onClick = { navigator.goBack() }) { Text("‹  ${strings.back}") }
                },
                actions = {
                    TextButton(onClick = { vm.dispatch(AddEditCategoryIntent.Save) }, enabled = !state.isSaving) {
                        Text(if (state.isSaving) strings.loading else strings.save)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            // Preview
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(state.color).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(state.iconThumbnail, fontSize = 32.sp)
                }
            }

            AppTextField(
                value = state.name,
                onValueChange = { vm.dispatch(AddEditCategoryIntent.UpdateName(it)) },
                label = strings.categoryName,
                errorText = state.nameError,
                modifier = Modifier.fillMaxWidth(),
            )

            AppTextField(
                value = state.description,
                onValueChange = { vm.dispatch(AddEditCategoryIntent.UpdateDescription(it)) },
                label = strings.categoryDescription,
                modifier = Modifier.fillMaxWidth(),
            )

            // Color picker
            Text(strings.selectColor, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                predefinedColors.forEach { hex ->
                    val selected = state.color == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { vm.dispatch(AddEditCategoryIntent.SelectColor(hex)) },
                    )
                }
            }

            // Icon picker
            Text(strings.selectIcon, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                predefinedIcons.forEach { icon ->
                    val selected = state.iconThumbnail == icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { vm.dispatch(AddEditCategoryIntent.SelectIcon(icon)) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(icon, fontSize = 24.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = if (state.isSaving) strings.loading else strings.save,
                onClick = { vm.dispatch(AddEditCategoryIntent.Save) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

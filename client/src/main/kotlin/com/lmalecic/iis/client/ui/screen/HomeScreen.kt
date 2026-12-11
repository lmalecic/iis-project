package com.lmalecic.iis.client.ui.screen

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.layout.fillMaxSize
import com.jakewharton.mosaic.layout.fillMaxWidth
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.lmalecic.iis.client.contenttype.ContentTypeRestClient
import com.lmalecic.iis.client.ui.component.BorderedTitledBox
import com.lmalecic.iis.client.ui.component.TextInput
import com.lmalecic.iis.client.ui.viewmodel.HomeViewModel

@Composable
internal fun HomeScreen(viewModel: HomeViewModel) {
    Column {
        BorderedTitledBox(
            modifier = Modifier.fillMaxWidth(),
            title = "Search"
        ) {
            TextInput(
                value = viewModel.queryInput,
                placeholder = "Enter full or partial city name...",
                onValueChange = viewModel::updateQuery,
                onSubmit = viewModel::submitQuery,
            )
        }
        BorderedTitledBox(
            title = "Content Types",
            modifier = Modifier.fillMaxSize()
        ) {
            // TODO: Fetch and render content types
        }
    }
}
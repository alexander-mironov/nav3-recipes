/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.nav3recipes.results.state

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

/**
 * This recipe demonstrates passing an state result to a previous screen. It does this by:
 *
 * - Providing a [ResultStore]
 * - Calling [ResultStore.getResultState] in the receiving screen
 * - Calling [ResultStore.setResult] from the sending screen.
 */

@Serializable
data object Home : NavKey

@Serializable
class ResultPage : NavKey

class ResultStateActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val resultStore = rememberResultStore()
            CompositionLocalProvider(LocalResultStore.provides(resultStore)) {
                Scaffold { paddingValues ->
                    val backStack = rememberNavBackStack(Home)

                    NavDisplay(
                        backStack = backStack,
                        modifier = Modifier.padding(paddingValues),
                        onBack = { backStack.removeLastOrNull() },
                        sceneStrategy = remember { DialogSceneStrategy() },
                        entryProvider = entryProvider {
                            entry<Home> {
                                val name = resultStore.getResultState<Name?>()

                                Column {
                                    Text("Welcome to Nav3")
                                    Button(onClick = {
                                        backStack.add(ResultPage())
                                    }) {
                                        Text("Click to provide a name")
                                    }
                                    if (name == null) {
                                        Text("I don't know who you are")
                                    } else {
                                        Text("Hi, $name")
                                    }
                                }
                            }
                            entry<ResultPage>(metadata = DialogSceneStrategy.dialog()) {
                                Column {

                                    val state = rememberTextFieldState()
                                    OutlinedTextField(
                                        state = state,
                                        label = { Text("Please enter a name") }
                                    )

                                    Button(onClick = {
                                        resultStore.setResult<Name>(result = state.text.toString())
                                        backStack.removeLastOrNull()
                                    }) {
                                        Text("Return name")
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

typealias Name = String

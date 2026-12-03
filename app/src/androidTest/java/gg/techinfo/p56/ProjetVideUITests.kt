/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package gg.techinfo.p56

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import org.junit.Rule
import org.junit.Test

class ProjetVideUITests {

    @get:Rule
    val regles = createComposeRule()

    @Test
    fun addition1PLus1() {
        regles.setContent {
            ProjetVideTheme()  {
                Surface (modifier = Modifier.fillMaxSize()){
                    VideLayout()
                }
            }
        }
        //effacer
        regles.onNodeWithText("v1").performTextClearance()
        regles.onNodeWithText("v2").performTextClearance()

        regles.onNodeWithText("v1").performTextInput("1")
        regles.onNodeWithText("v2").performTextInput("1")

        regles.onNodeWithText("1+1=2").assertExists(
            "Le résultat n'est pas bon!."
        )

    }
    @Test
    fun additionAPLus1() {
        regles.setContent {
            ProjetVideTheme()  {
                Surface (modifier = Modifier.fillMaxSize()){
                    VideLayout()
                }
            }
        }
        //effacer
        regles.onNodeWithText("v1").performTextClearance()
        regles.onNodeWithText("v2").performTextClearance()

        regles.onNodeWithText("v1").performTextInput("A")
        regles.onNodeWithText("v2").performTextInput("1")

        regles.onNodeWithText("0+1=1").assertExists(
            "Le résultat n'est pas bon!."
        )

    }

}

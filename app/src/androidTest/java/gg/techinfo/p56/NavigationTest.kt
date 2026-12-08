package gg.techinfo.p56

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import gg.techinfo.p56.navigation.Navigation
import gg.techinfo.p56.navigation.EcranApplication
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class NavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController

    @Before
    fun preparerNavigation() {

        composeTestRule.setContent {

            navController = TestNavHostController(
                LocalContext.current
            ).apply {
                navigatorProvider.addNavigator(
                    ComposeNavigator()
                )
            }

            ProjetVideTheme {
                Navigation(navController = navController)
            }
        }
    }

    private fun verifierEcran(ecran: EcranApplication) {

        composeTestRule.runOnIdle {

            assertEquals(
                ecran.name,
                navController.currentBackStackEntry
                    ?.destination?.route
            )
        }
    }

    private fun continuerCommeInvite() {

        val bouton = hasText("Continuer en tant qu'invité") and
                isEnabled()

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodes(bouton)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNode(bouton)
            .performClick()
    }

    @Test
    fun verifierEcranInitial() {

        verifierEcran(EcranApplication.SelectionProfil)
    }

    @Test
    fun naviguerVersAccueil() {

        continuerCommeInvite()

        verifierEcran(EcranApplication.Accueil)
    }

    @Test
    fun naviguerVersBibliotheque() {

        continuerCommeInvite()

        composeTestRule
            .onNodeWithText("Bibliothèque")
            .performClick()

        verifierEcran(EcranApplication.BiblioUtilisateur)
    }

    @Test
    fun naviguerVersProfil() {

        continuerCommeInvite()

        composeTestRule
            .onNodeWithText("Profil")
            .performClick()

        verifierEcran(EcranApplication.Profil)
    }

    @Test
    fun retournerVersAccueil() {

        continuerCommeInvite()

        composeTestRule
            .onNodeWithText("Bibliothèque")
            .performClick()

        composeTestRule
            .onNodeWithText("Accueil")
            .performClick()

        verifierEcran(EcranApplication.Accueil)
    }
}

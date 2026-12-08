
package gg.techinfo.p56

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import gg.techinfo.p56.data.LivreSauvegarde
import gg.techinfo.p56.ui.EcranDetails
import gg.techinfo.p56.ui.EcranBiblioUtilisateur
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals

class EcransTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Vérifier les informations d'un livre
    @Test
    fun afficherDetailsLivre() {

        composeTestRule.setContent {

            ProjetVideTheme {

                EcranDetails(
                    titre = "Twisted Love",
                    auteur = "Ana Huang",
                    annee = 2021,
                    description = "Description du livre.",
                    onRetour = {},
                    onAjouter = {},
                    profilActif = true
                )
            }
        }

        composeTestRule
            .onNodeWithText("Twisted Love")
            .assertExists()

        composeTestRule
            .onNodeWithText("Ana Huang")
            .assertExists()

        composeTestRule
            .onNodeWithText("Publié en 2021")
            .assertExists()

        composeTestRule
            .onNodeWithText("Description du livre.")
            .assertExists()
    }

    // Vérifier les restrictions pour un invité
    @Test
    fun afficherRestrictionsInvite() {

        composeTestRule.setContent {

            ProjetVideTheme {

                EcranDetails(
                    titre = "Twisted Love",
                    auteur = "Ana Huang",
                    annee = 2021,
                    description = "Description du livre.",
                    onRetour = {},
                    onAjouter = {},
                    profilActif = false
                )
            }
        }

        composeTestRule
            .onNodeWithText("Profil requis")
            .assertExists()

        composeTestRule
            .onNodeWithText("Sélectionner un profil")
            .assertExists()

        composeTestRule
            .onNodeWithText("Ajouter à ma bibliothèque")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithText("Statut de lecture")
            .assertDoesNotExist()
    }

    // Vérifier le bouton d'ajout
    @Test
    fun afficherBoutonAjoutProfilActif() {

        var statutChoisi = ""

        composeTestRule.setContent {

            ProjetVideTheme {

                EcranDetails(
                    titre = "Twisted Love",
                    auteur = "Ana Huang",
                    annee = 2021,
                    description = "Description du livre.",
                    onRetour = {},
                    onAjouter = { statut ->
                        statutChoisi = statut
                    },
                    profilActif = true
                )
            }
        }

        composeTestRule
            .onNodeWithText("Statut de lecture")
            .assertExists()

        composeTestRule
            .onNodeWithText("Ajouter à ma bibliothèque")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals("À lire", statutChoisi)
        }
    }

    // Vérifier une bibliothèque vide
    @Test
    fun afficherBibliothequeVide() {

        composeTestRule.setContent {

            ProjetVideTheme {

                EcranBiblioUtilisateur(
                    livres = emptyList(),
                    onRetirer = {},
                    onModifierStatut = { _, _ -> }
                )
            }
        }

        composeTestRule
            .onNodeWithText("Ma bibliothèque")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Votre bibliothèque est vide.")
            .assertIsDisplayed()
    }

    // Vérifier l'affichage d'un livre sauvegardé
    @Test
    fun afficherLivreSauvegarde() {

        val livre = LivreSauvegarde(
            profilId = 1,
            idLivre = "/works/OL123W",
            titre = "Twisted Love",
            auteur = "Ana Huang",
            annee = 2021,
            couverture = null,
            statut = "À lire"
        )

        composeTestRule.setContent {

            ProjetVideTheme {

                EcranBiblioUtilisateur(
                    livres = listOf(livre),
                    onRetirer = {},
                    onModifierStatut = { _, _ -> }
                )
            }
        }

        composeTestRule
            .onNodeWithText("Twisted Love")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Ana Huang")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Retirer")
            .assertExists()
    }
}

package com.nthdimensional.space.flashcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navArgument
import androidx.navigation.compose.rememberNavController
import com.nthdimensional.space.flashcards.ui.theme.FlashCardsTheme
import com.nthdimensional.space.flashcards.ui.FlashCardsViewModel
import com.nthdimensional.space.flashcards.ui.screens.DeckDetailScreen
import com.nthdimensional.space.flashcards.ui.screens.DeckListScreen
import com.nthdimensional.space.flashcards.ui.screens.PlayScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlashCardsTheme {
                App()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val vm = remember { FlashCardsViewModel() }
    LaunchedEffect(Unit) { vm.refresh() }
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            androidx.compose.material3.ModalDrawerSheet {
                NavigationDrawerItem(
                    label = { Text("Decks") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("decks") { popUpTo(0) }
                    },
                    modifier = Modifier.padding(8.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("FlashCards") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { if (drawerState.isOpen) drawerState.close() else drawerState.open() } }) {
                            Icon(androidx.compose.material.icons.Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(navController = navController, startDestination = "decks", modifier = Modifier.padding(innerPadding)) {
                composable("decks") {
                    DeckListScreen(
                        decks = vm.decks,
                        onCreateDeck = { name ->
                            val deck = vm.createDeck(name)
                            navController.navigate("deck/${deck.id}")
                        },
                        onRenameDeck = { id, newName -> vm.renameDeck(id, newName) },
                        onViewDeck = { id -> navController.navigate("deck/$id") },
                        onPlayDeck = { id -> navController.navigate("play/$id") }
                    )
                }
                composable(
                    route = "deck/{deckId}",
                    arguments = listOf(navArgument("deckId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                    val deck = vm.getDeck(deckId)
                    if (deck != null) {
                        DeckDetailScreen(
                            deck = deck,
                            onAddCard = { f, b -> vm.addCard(deckId, f, b) },
                            onUpdateCard = { cardId, f, b -> vm.updateCard(deckId, cardId, f, b) }
                        )
                    } else {
                        Text("Deck not found", modifier = Modifier.padding(16.dp))
                    }
                }
                composable(
                    route = "play/{deckId}",
                    arguments = listOf(navArgument("deckId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val deckId = backStackEntry.arguments?.getString("deckId") ?: return@composable
                    val deck = vm.getDeck(deckId)
                    if (deck != null) {
                        PlayScreen(deck = deck, onExit = { navController.popBackStack() })
                    } else {
                        Text("Deck not found", modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}
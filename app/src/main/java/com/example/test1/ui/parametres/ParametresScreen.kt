package com.example.test1.ui.parametres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.test1.data.local.Tri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParametresScreen(
    vm: ParametresViewModel = viewModel(factory = ParametresViewModel.Factory),
    onBack: () -> Unit = {}
) {
    val p by vm.parametres.collectAsStateWithLifecycle()
    val profil by vm.profil.collectAsStateWithLifecycle()

    // Texte saisi : null tant que l'utilisateur n'a pas tapé, on affiche alors la valeur enregistrée
    var specialiteSaisie by rememberSaveable { mutableStateOf<String?>(null) }
    val specialiteAffichee = specialiteSaisie ?: profil.specialite

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paramètres") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Profil du soignant (DataStore typé)
            Text(
                text = if (profil.nom.isBlank() && profil.specialite.isBlank())
                    "Profil non renseigné"
                else
                    "Dr ${profil.nom} — ${profil.specialite}",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = specialiteAffichee,
                onValueChange = {
                    specialiteSaisie = it
                    vm.changerSpecialite(it)
                },
                label = { Text("Spécialité") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Ordre de tri (DataStore : Preferences)
            Text("Trier les patients par")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tri.entries.forEach { t ->
                    FilterChip(
                        selected = p.tri == t,
                        onClick = { vm.choisirTri(t) },
                        label = { Text(t.name) }
                    )
                }
            }

            // Thème sombre
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Thème sombre", Modifier.weight(1f))
                Switch(
                    checked = p.themeSombre,
                    onCheckedChange = { vm.basculerTheme(it) }
                )
            }
        }
    }
}

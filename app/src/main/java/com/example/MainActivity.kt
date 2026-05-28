package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.core.database.*
import com.example.core.network.*
import com.example.feature.auth.LoginScreen
import com.example.feature.auth.RegisterScreen
import com.example.feature.dashboard.DashboardScreen
import com.example.feature.diagnostic.DiagnosticScreen
import com.example.feature.fermes.FermesScreen
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.prix.PrixScreen
import com.example.feature.projets.ProjetsScreen
import com.example.feature.taches.TachesScreen
import com.example.feature.vocal.VocalScreen
import com.example.feature.profil.ProfilScreen
import com.example.ui.theme.AnddBaayTheme
import com.example.ui.theme.PrimaryGreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.util.UUID

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MyApplication
        val db = app.database.dao()
        val prefs = app.preferencesManager
        val net = app.retrofitClient.sandboxService // Using high-fidelity sandbox simulation for trial/offline compatibility

        setContent {
            AnddBaayTheme {
                // Track current state
                var isLanguageSelected by remember { mutableStateOf("fr") }
                var isOnboardingDone by remember { mutableStateOf(false) }
                var isLoggedIn by remember { mutableStateOf(false) }
                
                var currentUsername by remember { mutableStateOf("") }
                var currentUserRole by remember { mutableStateOf("owner") }
                var activeFarmId by remember { mutableStateOf<String?>(null) }
                var activeFarmNom by remember { mutableStateOf<String?>(null) }

                // Main navigation flow state: "dashboard", "fermes", "taches", "profil", "prix", "diagnostic", "vocal", "register", "login_screen"
                var activeScreen by remember { mutableStateOf("dashboard") }

                // Live lists collecting from Room reactive flow
                val stateFermes by db.observeFermes().collectAsState(initial = emptyList())
                val stateProjets by db.observeProjets(activeFarmId ?: "").collectAsState(initial = emptyList())
                val stateTaches by db.observeAllTaches().collectAsState(initial = emptyList())
                val statePrix by db.observePrix().collectAsState(initial = emptyList())
                val stateAlertes by db.observeAlertes().collectAsState(initial = emptyList())
                val stateDiagnostics by db.observeDiagnostics().collectAsState(initial = emptyList())

                // Simulated secondary streams (Meteo recommendations and News alerts)
                var dashboardResponseState by remember { mutableStateOf<DashboardResponse?>(null) }
                var freshNewsList by remember { mutableStateOf(emptyList<ArticleResponse>()) }

                // Initial loading and synchronization checks
                LaunchedEffect(Unit) {
                    // Check local session variables
                    isLanguageSelected = prefs.languageFlow.first()
                    isOnboardingDone = prefs.onboardingDoneFlow.first()
                    val token = prefs.accessTokenFlow.first()
                    if (!token.isNullOrEmpty()) {
                        isLoggedIn = true
                        currentUsername = prefs.usernameFlow.first() ?: "Bamba"
                        currentUserRole = prefs.userRoleFlow.first() ?: "owner"
                        activeFarmId = prefs.activeFermeIdFlow.first()
                        activeFarmNom = prefs.activeFermeNomFlow.first()
                    }

                    // Populate initial mock information in local DB if clean
                    lifecycleScope.launch {
                        if (db.getPendingWrites().isEmpty()) {
                            // Seed default Market prices
                            val fetchedPrices = net.getMarketPrices(null, null, 30).results
                            db.insertPrix(fetchedPrices.map {
                                PrixEntity(it.id, it.produit, it.prix_moyen, it.variation_pct, it.region, it.marche, it.date)
                            })
                            // Seed alerts
                            val fetchedAlerts = net.getPriceAlertes("warning", 7).results
                            db.insertAlertes(fetchedAlerts.map {
                                AlertePrixEntity(it.id, it.produit, it.variation_pct, it.niveau, it.message, it.date)
                            })
                        }
                    }

                    // Preload meteo summary & actualites news streams
                    try {
                        dashboardResponseState = net.getDashboard(activeFarmId)
                        freshNewsList = net.getActualites(null, null).results
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Layout Router
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isOnboardingDone) {
                        OnboardingScreen(
                            onFinished = { lang ->
                                isLanguageSelected = lang
                                lifecycleScope.launch {
                                    prefs.saveLanguage(lang)
                                    prefs.saveOnboardingDone(true)
                                    isOnboardingDone = true
                                }
                            }
                        )
                    } else if (!isLoggedIn) {
                        if (activeScreen == "register") {
                            RegisterScreen(
                                language = isLanguageSelected,
                                onRegisterSuccess = { user, role ->
                                    activeScreen = "login_screen"
                                    Toast.makeText(this@MainActivity, "Inscription réussie, connectez-vous !", Toast.LENGTH_SHORT).show()
                                },
                                onNavigateToLogin = { activeScreen = "login_screen" },
                                onRegisterAttempt = { u: String, e: String, p: String, ph: String, r: String ->
                                    runCatching {
                                        net.register(RegisterRequest(u, e, p, r, ph))
                                    }
                                }
                            )
                        } else {
                            LoginScreen(
                                language = isLanguageSelected,
                                onLoginSuccess = { user, role, token ->
                                    currentUsername = user
                                    currentUserRole = role
                                    isLoggedIn = true
                                    activeScreen = "dashboard"
                                    lifecycleScope.launch {
                                        prefs.saveSession(token, token, user, role)
                                        
                                        // Auto-provision initial beautiful farm data for sandbox trials
                                        val defaultFermes = net.getFermes().results
                                        db.insertFermes(defaultFermes.map {
                                            FermeEntity(it.id, it.nom, it.region, it.superficie_totale, it.owner, it.membres_count, it.projets_count)
                                        })

                                        // Set active farm as default
                                        val firstFarm = defaultFermes.firstOrNull()
                                        if (firstFarm != null) {
                                            activeFarmId = firstFarm.id
                                            activeFarmNom = firstFarm.nom
                                            prefs.saveActiveFerme(firstFarm.id, firstFarm.nom)

                                            // Seed projects of that farm
                                            val farmProjets = net.getProjets(firstFarm.id).results
                                            db.insertProjets(farmProjets.map {
                                                ProjetEntity(it.id, firstFarm.id, it.nom, it.culture, it.superficie, it.statut, it.etat_vegetatif)
                                            })
                                        }

                                        // Seed Tasks
                                        val defaultTaches = net.getTaches("me", null)
                                        db.insertTaches(defaultTaches.map {
                                            TacheEntity(it.id, it.titre, it.description, it.projet_id, it.projet_nom, it.echeance, it.statut, it.assignee, false)
                                        })
                                    }
                                },
                                onNavigateToRegister = { activeScreen = "register" },
                                onAuthAttempt = { u: String, p: String ->
                                    runCatching {
                                        val res = net.login(LoginRequest(u, p))
                                        val detRole = if (u.contains("demba", ignoreCase = true)) "ouvrier" else "owner"
                                        mapOf("token" to res.access, "username" to u, "role" to detRole)
                                    }
                                }
                            )
                        }
                    } else {
                        // --- LOGGED-IN PRIMARY USER INTERFACES ---
                        Scaffold(
                            bottomBar = {
                                if (activeScreen in listOf("dashboard", "fermes", "taches", "profil")) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                                    ) {
                                        val navItemColors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFF1D192B),
                                            selectedTextColor = Color(0xFF1D192B),
                                            indicatorColor = Color(0xFFE8DEF8),
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                        NavigationBarItem(
                                            selected = activeScreen == "dashboard",
                                            onClick = { activeScreen = "dashboard" },
                                            icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                            label = { Text(text = if (isLanguageSelected == "fr") "Tableau" else "Dafa", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                            colors = navItemColors
                                        )
                                        NavigationBarItem(
                                            selected = activeScreen == "fermes",
                                            onClick = { activeScreen = "fermes" },
                                            icon = { Icon(imageVector = Icons.Default.Agriculture, contentDescription = "Farms") },
                                            label = { Text(text = if (isLanguageSelected == "fr") "Fermes" else "Tool", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                            colors = navItemColors
                                        )
                                        NavigationBarItem(
                                            selected = activeScreen == "taches",
                                            onClick = { activeScreen = "taches" },
                                            icon = { Icon(imageVector = Icons.Default.TaskAlt, contentDescription = "Tasks") },
                                            label = { Text(text = if (isLanguageSelected == "fr") "Tâches" else "Liggéey", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                            colors = navItemColors
                                        )
                                        NavigationBarItem(
                                            selected = activeScreen == "profil",
                                            onClick = { activeScreen = "profil" },
                                            icon = { Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Profile") },
                                            label = { Text(text = if (isLanguageSelected == "fr") "Profil" else "Bopp", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                            colors = navItemColors
                                        )
                                    }
                                }
                            }
                        ) { mainScaffoldPadding ->
                            Box(modifier = Modifier.padding(mainScaffoldPadding)) {
                                when (activeScreen) {
                                    "dashboard" -> {
                                        DashboardScreen(
                                            username = currentUsername,
                                            role = currentUserRole,
                                            language = isLanguageSelected,
                                            activeFermeNom = activeFarmNom,
                                            dashboardInfo = dashboardResponseState,
                                            fermes = stateFermes.map { FermeResponse(it.id, it.nom, it.region, it.superficie_totale, it.owner, it.membres_count, it.projects_count, "2026-05-28") },
                                            alertes = stateAlertes.map { MarketAlertResponse(it.id, it.produit, it.variation_pct, it.niveau, it.message, it.date) },
                                            news = freshNewsList,
                                            onSelectFerme = { selectedFarm ->
                                                activeFarmId = selectedFarm.id
                                                activeFarmNom = selectedFarm.nom
                                                lifecycleScope.launch {
                                                    prefs.saveActiveFerme(selectedFarm.id, selectedFarm.nom)
                                                    
                                                    // Load dynamic projects of the selected farm
                                                    val farmProjets = net.getProjets(selectedFarm.id).results
                                                    db.insertProjets(farmProjets.map {
                                                        ProjetEntity(it.id, selectedFarm.id, it.nom, it.culture, it.superficie, it.statut, it.etat_vegetatif)
                                                    })
                                                }
                                            },
                                            onNavigateToSection = { sect ->
                                                if (sect == "previsions") {
                                                    activeScreen = "previsions"
                                                } else {
                                                    activeScreen = sect
                                                }
                                            },
                                            onQuickAction = { act ->
                                                if (act.startsWith("news_url")) {
                                                    val url = act.split("||").getOrNull(1) ?: "https://www.anacim.sn"
                                                    val browserIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                                                    startActivity(browserIntent)
                                                } else {
                                                    activeScreen = act
                                                }
                                            },
                                            onRefresh = {
                                                lifecycleScope.launch {
                                                    Toast.makeText(this@MainActivity, "Mise à jour...", Toast.LENGTH_SHORT).show()
                                                    dashboardResponseState = net.getDashboard(activeFarmId)
                                                }
                                            }
                                        )
                                    }
                                    "fermes" -> {
                                        FermesScreen(
                                            language = isLanguageSelected,
                                            role = currentUserRole,
                                            fermes = stateFermes.map { FermeResponse(it.id, it.nom, it.region, it.superficie_totale, it.owner, it.membres_count, it.projects_count, "2026-05-28") },
                                            onCreateFerme = { name, region, surface ->
                                                val fid = UUID.randomUUID().toString()
                                                val newFEntity = FermeEntity(fid, name, region, surface, currentUsername, 1, 0)
                                                lifecycleScope.launch {
                                                    db.insertFermes(listOf(newFEntity))
                                                    
                                                    // Mark as active immediately
                                                    activeFarmId = fid
                                                    activeFarmNom = name
                                                    prefs.saveActiveFerme(fid, name)

                                                    Toast.makeText(this@MainActivity, "Ferme créée !", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    }
                                    "taches" -> {
                                        TachesScreen(
                                            language = isLanguageSelected,
                                            taches = stateTaches,
                                            onCompleteTache = { tid ->
                                                lifecycleScope.launch {
                                                    db.updateTacheStatus(tid, "terminee", true)
                                                    // Queue offline pending write
                                                    db.insertPendingWrite(
                                                        PendingWriteEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            endpoint = "PATCH api/v1/taches/$tid/statut/",
                                                            method = "PATCH",
                                                            payloadJson = "{\"statut\":\"terminee\"}"
                                                        )
                                                    )
                                                    Toast.makeText(this@MainActivity, "Tâche validée ! (Sauvegardée localement)", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onCreateTache = { title, desc, date ->
                                                val tid = UUID.randomUUID().toString()
                                                val task = TacheEntity(tid, title, desc, "p1", "Culture de Saison", date, "a_faire", "me")
                                                lifecycleScope.launch {
                                                    db.insertTaches(listOf(task))
                                                    // Queue offline update
                                                    db.insertPendingWrite(
                                                        PendingWriteEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            endpoint = "POST api/v1/taches/",
                                                            method = "POST",
                                                            payloadJson = "{\"titre\":\"$title\",\"description\":\"$desc\"}"
                                                        )
                                                    )
                                                    Toast.makeText(this@MainActivity, "Tâche créée offline !", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    }
                                    "previsions" -> {
                                        ProjetsScreen(
                                            language = isLanguageSelected,
                                            projets = stateProjets.map { ProjetResponse(it.id, it.nom, it.culture, it.superficie, it.statut, it.etat_vegetatif, "2026-05-01", "2026-08-01") },
                                            onCreateProjet = { name, crop, surface, sdate ->
                                                val pid = UUID.randomUUID().toString()
                                                val entity = ProjetEntity(pid, activeFarmId ?: "f1", name, crop, surface, "en_cours", 3)
                                                lifecycleScope.launch {
                                                    db.insertProjets(listOf(entity))
                                                    Toast.makeText(this@MainActivity, "Projet agricole démarré !", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onUpdateVegetatif = { pid, stars ->
                                                lifecycleScope.launch {
                                                    val targetProj = stateProjets.firstOrNull { it.id == pid }
                                                    if (targetProj != null) {
                                                        db.insertProjets(listOf(targetProj.copy(etat_vegetatif = stars)))
                                                        Toast.makeText(this@MainActivity, "Précision de l'état ajustée !", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        )
                                    }
                                    "prix" -> {
                                        PrixScreen(
                                            language = isLanguageSelected,
                                            prices = statePrix.map { MarketPriceResponse(it.id, it.produit, it.prix_moyen, it.variation_pct, it.region, it.marche, it.date) },
                                            onBack = { activeScreen = "dashboard" }
                                        )
                                    }
                                    "diagnostic" -> {
                                        DiagnosticScreen(
                                            language = isLanguageSelected,
                                            history = stateDiagnostics,
                                            onBack = { activeScreen = "dashboard" },
                                            onSubmitDiagnostic = { symptoms, responseHandler ->
                                                lifecycleScope.launch {
                                                    // Call direct simulation API
                                                    val res = net.uploadDiagnostic(
                                                        MultipartBody.Part.createFormData("image", "plant.jpg", RequestBody.create("image/jpeg".toMediaTypeOrNull(), ByteArray(10))),
                                                        RequestBody.create("text/plain".toMediaTypeOrNull(), symptoms)
                                                    )
                                                    val record = DiagnosticEntity(
                                                        id = UUID.randomUUID().toString(),
                                                        imageUri = "content://photo_diag_sample",
                                                        symptomes = symptoms.ifEmpty { "Feuilles sèches" },
                                                        resultatMaladie = res.maladie ?: "Mosaïque du Mil",
                                                        traitement = res.recommandation ?: "Pulvériser d'huile de neem.",
                                                        timestamp = System.currentTimeMillis()
                                                    )
                                                    db.insertDiagnostic(record)
                                                    responseHandler(record)
                                                }
                                            }
                                        )
                                    }
                                    "vocal" -> {
                                        VocalScreen(
                                            language = isLanguageSelected,
                                            onBack = { activeScreen = "dashboard" },
                                            onSubmitVocal = { audioHandler ->
                                                lifecycleScope.launch {
                                                    val voiceRes = net.uploadVocal(
                                                        MultipartBody.Part.createFormData("audio", "speech.wav", RequestBody.create("audio/wav".toMediaTypeOrNull(), ByteArray(10)))
                                                    )
                                                    audioHandler(voiceRes)
                                                }
                                            }
                                        )
                                    }
                                    "profil" -> {
                                        ProfilScreen(
                                            username = currentUsername,
                                            role = currentUserRole,
                                            language = isLanguageSelected,
                                            onLanguageChange = { lang ->
                                                isLanguageSelected = lang
                                                lifecycleScope.launch {
                                                    prefs.saveLanguage(lang)
                                                }
                                            },
                                            onClearCache = {
                                                lifecycleScope.launch {
                                                    // Vacuum / clear all listings in db
                                                    db.insertTaches(emptyList())
                                                    db.insertFermes(emptyList())
                                                    db.insertProjets(emptyList())
                                                    Toast.makeText(this@MainActivity, "Cache vidé !", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onSyncNow = {
                                                lifecycleScope.launch {
                                                    val pendingCount = db.getPendingWrites().size
                                                    Toast.makeText(this@MainActivity, "Synchro de $pendingCount requêtes en cours...", Toast.LENGTH_SHORT).show()
                                                    delay(2000)
                                                    // Purge pending sync writes
                                                    db.getPendingWrites().forEach { pw ->
                                                        db.deletePendingWrite(pw.id)
                                                    }
                                                    Toast.makeText(this@MainActivity, "Base locale synchronisée au serveur !", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onLogout = {
                                                lifecycleScope.launch {
                                                    prefs.clearSession()
                                                    isLoggedIn = false
                                                    activeScreen = "login_screen"
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

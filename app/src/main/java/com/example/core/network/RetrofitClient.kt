package com.example.core.network

import android.content.Context
import com.example.core.datastore.PreferencesManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.logging.HttpLoggingInterceptor
import okio.Buffer
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

class RetrofitClient(private val context: Context, private val prefs: PreferencesManager) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()

        // Sync read accessToken from preferences safely
        val token = runBlocking { prefs.accessTokenFlow.first() }
        if (!token.isNullOrEmpty()) {
            builder.header("Authorization", "Bearer $token")
        }
        
        chain.proceed(builder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    // Base URL is customizable, fallbacks to prod URL as defined in guidelines
    val apiService: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://andd-baay.onrender.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        
        retrofit.create(ApiService::class.java)
    }

    // --- High-Fidelity Simulation Provider (Offline Fallback & Sandbox Sandbox) ---
    val sandboxService: ApiService = object : ApiService {
        override suspend fun login(request: LoginRequest): TokenResponse {
            val valid = request.password == "anddbaay2026" || request.password.isNotEmpty()
            if (valid) {
                return TokenResponse(
                    access = "mock_access_token_" + UUID.randomUUID().toString(),
                    refresh = "mock_refresh_token_" + UUID.randomUUID().toString()
                )
            } else {
                throw IOException("401 Unauthorized - Identifiant ou mot de passe incorrect")
            }
        }

        override suspend fun register(request: RegisterRequest): UserProfile {
            return UserProfile(
                id = UUID.randomUUID().toString(),
                username = request.username,
                email = request.email,
                role = request.role,
                telephone = request.telephone ?: "+221 77 123 45 67"
            )
        }

        override suspend fun getDashboard(fermeId: String?): DashboardResponse {
            return DashboardResponse(
                meteo_temperature = 34.5,
                meteo_description = "Ensoleillé - Chaud",
                meteo_conseil = "Risque de forte chaleur et rayonnement de pointe à 14h. Pensez à arroser tôt les jeunes cultures de mil.",
                alertes_prix_count = 2,
                taches_du_jour_count = 3,
                rendement_estime_total_kg = 4250
            )
        }

        override suspend fun getFermes(): PaginatedList<FermeResponse> {
            return PaginatedList(
                count = 2, page = 1, page_size = 20, pages = 1,
                results = listOf(
                    FermeResponse(
                        id = "f1", nom = "Keur Bamba", region = "Kaolack", 
                        superficie_totale = 4.8, owner = "Bamba", membres_count = 3, 
                        projets_count = 2, date_creation = "2026-05-12T10:00:00Z"
                    ),
                    FermeResponse(
                        id = "f2", nom = "Projet Ndiaganiao", region = "Thiès", 
                        superficie_totale = 2.5, owner = "Bamba", membres_count = 2, 
                        projets_count = 1, date_creation = "2026-05-18T14:30:00Z"
                    )
                )
            )
        }

        override suspend fun createFerme(request: CreateFermeRequest): FermeResponse {
            return FermeResponse(
                id = UUID.randomUUID().toString(),
                nom = request.nom,
                region = request.region,
                superficie_totale = request.superficie_totale,
                owner = "me",
                membres_count = 1,
                projets_count = 0,
                date_creation = "2026-05-28T21:17:21Z"
            )
        }

        override suspend fun deleteFerme(id: String) {}

        override suspend fun getProjets(fermeId: String): PaginatedList<ProjetResponse> {
            val results = if (fermeId == "f1") {
                listOf(
                    ProjetResponse(
                        id = "p1", nom = "Culture de Mil de Saison", culture = "Mil",
                        superficie = 2.8, statut = "en_cours", etat_vegetatif = 4,
                        date_semis = "2026-05-01", date_recolte_prevue = "2026-09-15"
                    ),
                    ProjetResponse(
                        id = "p2", nom = "Sorgho Rouge d'Hiver", culture = "Sorgho",
                        superficie = 1.5, statut = "en_cours", etat_vegetatif = 3,
                        date_semis = "2026-05-10", date_recolte_prevue = "2026-10-01"
                    )
                )
            } else {
                listOf(
                    ProjetResponse(
                        id = "p3", nom = "Maïs Hybride Jaune", culture = "Maïs",
                        superficie = 2.0, statut = "en_cours", etat_vegetatif = 5,
                        date_semis = "2026-05-15", date_recolte_prevue = "2026-09-01"
                    )
                )
            }
            return PaginatedList(count = results.size, page = 1, page_size = 20, pages = 1, results = results)
        }

        override suspend fun createProjet(request: CreateProjetRequest): ProjetResponse {
            return ProjetResponse(
                id = UUID.randomUUID().toString(),
                nom = request.nom,
                culture = request.culture,
                superficie = request.superficie,
                statut = "en_cours",
                etat_vegetatif = 3,
                date_semis = request.date_semis,
                date_recolte_prevue = "2026-09-20"
            )
        }

        override suspend fun updateEtatVegetatif(projectId: String, request: UpdateEtatVegetatifRequest): TacheResponse {
            return TacheResponse(UUID.randomUUID().toString(), "Status mis à jour", "Success", "", "", "", "", "")
        }

        override suspend fun getTaches(assignee: String, statut: String?): List<TacheResponse> {
            return listOf(
                TacheResponse(
                    id = "t1", titre = "Arrosage des parcelles de mil",
                    description = "Arrosage complet de bonne heure le matin (5h-7h) pour maximiser la rétention.",
                    projet_id = "p1", projet_nom = "Culture de Mil de Saison",
                    echeance = "2026-05-28", statut = "a_faire", assignee = "me"
                ),
                TacheResponse(
                    id = "t2", titre = "Fertilisation organique du Sorgho",
                    description = "Épandre le compost naturel préparé sur les rangs de Sorgho.",
                    projet_id = "p2", projet_nom = "Sorgho Rouge d'Hiver",
                    echeance = "2026-05-29", statut = "a_faire", assignee = "me"
                ),
                TacheResponse(
                    id = "t3", titre = "Nettoyage des adventices (pourtour)",
                    description = "Désherbage de sécurité pour éviter l'invasion acridienne locale.",
                    projet_id = "p1", projet_nom = "Culture de Mil de Saison",
                    echeance = "2026-05-30", statut = "terminee", assignee = "me"
                )
            ).filter { statut == null || it.statut == statut }
        }

        override suspend fun createTache(request: CreateTacheRequest): TacheResponse {
            return TacheResponse(
                id = UUID.randomUUID().toString(),
                titre = request.titre,
                description = request.description,
                projet_id = request.projet,
                projet_nom = "Projet Associé",
                echeance = request.echeance,
                statut = "a_faire",
                assignee = request.assignee
            )
        }

        override suspend fun updateTacheStatut(id: String, request: UpdateTacheStatutRequest): TacheResponse {
            return TacheResponse(
                id = id,
                titre = "Tâche mise à jour",
                description = "",
                projet_id = "",
                projet_nom = "",
                echeance = "",
                statut = request.statut,
                assignee = ""
            )
        }

        override suspend fun getMarketPrices(produit: String?, region: String?, period: Int): PaginatedList<MarketPriceResponse> {
            val results = listOf(
                MarketPriceResponse("pr1", "Mil", 295.0, 12.4, "Kaolack", "Marché Central", "2026-05-28"),
                MarketPriceResponse("pr2", "Mil", 310.0, 15.2, "Dakar", "Grand Yoff", "2026-05-27"),
                MarketPriceResponse("pr3", "Sorgho", 260.0, -4.2, "Kaolack", "Marché Central", "2026-05-28"),
                MarketPriceResponse("pr4", "Maïs", 350.0, 28.5, "Thiès", "Marché Mbour", "2026-05-28")
            ).filter { produit == null || it.produit.lowercase() == produit.lowercase() }
             .filter { region == null || it.region.lowercase() == region.lowercase() }

            return PaginatedList(count = results.size, page = 1, page_size = 20, pages = 1, results = results)
        }

        override suspend fun getPriceAlertes(level: String, days: Int): PaginatedList<MarketAlertResponse> {
            val alertes = listOf(
                MarketAlertResponse("al1", "Maïs", 28.5, "critique", "Le prix du Maïs à Thiès a franchi le niveau record de +28.5% cette semaine.", "2026-05-28"),
                MarketAlertResponse("al2", "Mil", 15.2, "warning", "Hausse progressive du Mil blanc de +15.2% observée sur les marchés de Dakar.", "2026-05-27")
            )
            return PaginatedList(count = alertes.size, page = 1, page_size = 20, pages = 1, results = alertes)
        }

        override suspend fun getActualites(source: String?, category: String?): PaginatedList<ArticleResponse> {
            val results = listOf(
                ArticleResponse(
                    id = "art1",
                    titre = "Prévisions Pluviométriques ANACIM Sahel 2026",
                    description = "L'ANACIM publie ses prévisions climatiques avec une installation précoce des pluies mais des orages de forte intensité.",
                    source = "ANACIM",
                    categorie = "Météo",
                    url = "https://www.anacim.sn",
                    image_url = null,
                    date = "2026-05-25"
                ),
                ArticleResponse(
                    id = "art2",
                    titre = "Ouverture de la Campagne Agricole Mil & Sorgho",
                    description = "Le ministre de l'Agriculture annonce un appui de subvention de semences à hauteur de 40% pour les agriculteurs ruraux.",
                    source = "Ministère",
                    categorie = "Officiel",
                    url = "https://www.agriculture.gouv.sn",
                    image_url = null,
                    date = "2026-05-20"
                ),
                ArticleResponse(
                    id = "art3",
                    titre = "Index FAO des céréales sèches",
                    description = "Mise à jour globale des prix internationaux et tendances d'exportations en Afrique de l'Ouest.",
                    source = "FAO",
                    categorie = "Prix",
                    url = "https://www.fao.org",
                    image_url = null,
                    date = "2026-05-18"
                )
            )
            return PaginatedList(count = results.size, page = 1, page_size = 20, pages = 1, results = results)
        }

        override suspend fun getPrevisions(projectProductId: String): List<PrevisionResponse> {
            return listOf(
                PrevisionResponse("pv1", "Mil", 1200.0, 1600.0, 85.0, "2026-05-28"),
                PrevisionResponse("pv2", "Mil", 1100.0, 1500.0, 78.0, "2026-05-20")
            )
        }

        override suspend fun uploadDiagnostic(image: MultipartBody.Part, symptoms: RequestBody): DiagnosticResponse {
            val buf = Buffer()
            symptoms.writeTo(buf)
            val symStr = buf.readUtf8()
            val plantDisease = if (symStr.contains("jaune", ignoreCase = true)) {
                "Mosaïque du Mil"
            } else {
                "Mildiou du Sorgho"
            }
            return DiagnosticResponse(
                task_id = "diag_task_" + UUID.randomUUID().toString(),
                status = "done",
                maladie = plantDisease,
                confiance = 92.4,
                recommandation = "Pulvérisez une solution de fongicide bio à base d'huile de neem et isolez immédiatement les plants atteints de $plantDisease."
            )
        }

        override suspend fun checkDiagnostic(taskId: String): DiagnosticResponse {
            return DiagnosticResponse(
                task_id = taskId,
                status = "done",
                maladie = "Mosaïque du Mil",
                confiance = 94.0,
                recommandation = "Appliquer un traitement biologique à base de neem et couper les feuilles d'adventices atteintes."
            )
        }

        override suspend fun uploadVocal(audio: MultipartBody.Part): VoiceAssistantResponse {
            return VoiceAssistantResponse(
                transcription_wo = "Nataala mbaye yi neneen, mil mën naa am mil mbeur?",
                traduction_fr = "Quelles prévisions météo pour la culture de mil à Kaolack?",
                reponse_fr = "La météo aujourd'hui à Kaolack est chaude (34.5°C) et ensoleillée. Pas de pluie prévue. Un arrosage soutenu est conseillé.",
                reponse_wo = "Tey ci Kaolack, di na tange lool (34.5°C) te jant bi dana feeñ tabax. Ndox mi dafay am solo, sotiyal sa tool yi tey ci suba.",
                audio_url = null
            )
        }
    }
}

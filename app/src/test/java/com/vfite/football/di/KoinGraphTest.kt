package com.vfite.football.di

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.room.RoomDatabase
import com.vfite.football.data.db.FootballDatabase
import com.vfite.football.widget.WidgetMode
import com.vfite.football.widget.renderer.IRemoteViewRenderer
import io.ktor.client.engine.HttpClientEngine
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.definition.BeanDefinition
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.test.verify.verify

/**
 * Verifies the full Android + shared Koin graph that `FootballApplication` starts, so a missing or
 * mis-typed binding fails the build instead of a widget callback at runtime.
 */
class KoinGraphTest {

    // Never built: the tests only inspect definitions, they do not run them.
    private val appGraph: Module = module {
        includes(
            apiModule,
            databaseModule(Room.databaseBuilder<FootballDatabase>(ContextWrapper(null), "verify.db")),
            sharedDomainModule,
            networkModule,
            domainModule,
            systemModule
        )
    }

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `android and shared modules form a complete graph`() {
        appGraph.verify(
            // Supplied outside the graph: by androidContext(), by the caller of databaseModule(builder),
            // and by createHttpClientEngine() inside the HttpClient definition.
            extraTypes = listOf(Context::class, RoomDatabase.Builder::class, HttpClientEngine::class)
        )
    }

    /**
     * verify() only checks constructor dependencies between definitions. Renderers are looked up only at the
     * call site (`get(named(mode))` in `FootballWidgetProvider`), so their presence is asserted separately.
     */
    @Test
    fun `every widget mode has a renderer`() {
        val definitions = appGraph.allDefinitions()
        WidgetMode.entries.forEach { mode ->
            assertTrue(
                "No IRemoteViewRenderer bound with named(WidgetMode.$mode)",
                definitions.any { it.primaryType == IRemoteViewRenderer::class && it.qualifier == named(mode) }
            )
        }
    }

    @OptIn(KoinInternalApi::class)
    private fun Module.allDefinitions(): List<BeanDefinition<*>> =
        mappings.values.map { it.beanDefinition } + includedModules.flatMap { it.allDefinitions() }
}

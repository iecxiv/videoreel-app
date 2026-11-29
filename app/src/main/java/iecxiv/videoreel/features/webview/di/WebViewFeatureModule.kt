package iecxiv.videoreel.features.webview.di

import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.bind
import org.koin.dsl.module
import iecxiv.videoreel.di.envModule
import iecxiv.videoreel.env.data.model.EnvSession
import iecxiv.videoreel.features.webview.logic.EnvHttpAuthWebViewHttpAuthRequestHandler
import iecxiv.videoreel.features.webview.logic.SessionCertWebViewClientCertRequestHandler
import iecxiv.videoreel.features.webview.logic.WebViewClientCertRequestHandler
import iecxiv.videoreel.features.webview.logic.WebViewHttpAuthRequestHandler
import iecxiv.videoreel.features.webview.logic.WebViewInjectionScriptFactory
import iecxiv.videoreel.features.webview.logic.WebViewWVClient

val webViewFeatureModule = module {
    includes(envModule)

    single {
        WebViewInjectionScriptFactory()
    } bind WebViewInjectionScriptFactory::class

    // WebView client default implementation,
    // which doesn't have any session-related handlers.
    single {
        WebViewWVClient.Factory(
            sessionId = null,
            clientCertRequestHandler = null,
            httpAuthRequestHandler = null,
            injectionScriptFactory = get(),
        )
    } bind WebViewWVClient.Factory::class

    scope<EnvSession> {
        scoped {
            val session = get<EnvSession>()

            SessionCertWebViewClientCertRequestHandler(
                envConnectionParams = session.envConnectionParams,
                context = androidApplication(),
            )
        } bind WebViewClientCertRequestHandler::class

        scoped {
            val session = get<EnvSession>()

            EnvHttpAuthWebViewHttpAuthRequestHandler(
                envRootUrl = session.envConnectionParams.rootUrl,
                envHttpAuth = session.envConnectionParams.httpAuth,
            )
        } bind WebViewHttpAuthRequestHandler::class

        // WebView client for session scope, which has all the handlers.
        factory {
            val session = get<EnvSession>()

            WebViewWVClient.Factory(
                sessionId = session.id,
                clientCertRequestHandler = get(),
                httpAuthRequestHandler = get(),
                injectionScriptFactory = get(),
            )
        } bind WebViewWVClient.Factory::class
    }
}

package iecxiv.videoreel.features.welcome.view

import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.core.text.HtmlCompat
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.android.inject
import iecxiv.videoreel.R
import iecxiv.videoreel.base.view.BaseActivity
import iecxiv.videoreel.databinding.ActivityWelcomeBinding
import iecxiv.videoreel.extension.checkNotNull
import iecxiv.videoreel.extension.tryOrNull
import iecxiv.videoreel.features.welcome.data.storage.WelcomeScreenPreferences
import iecxiv.videoreel.util.InternalLinkMovementMethod

class WelcomeActivity : BaseActivity() {
    private lateinit var view: ActivityWelcomeBinding

    private val welcomeScreenPreferences: WelcomeScreenPreferences by inject()
    private val helpEmailAddress: String = getKoin()
        .getProperty<String>("helpEmailAddress")
        .checkNotNull { "Missing help email address" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Notice: there are layouts for multiple dimens.
        view = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(view.root)

        initText()
        initButtons()
    }

    private fun initText() {
        view.mainTextView.text = HtmlCompat.fromHtml(
            getString(
                R.string.template_welcome_text,
                helpEmailAddress,
            ),
            HtmlCompat.FROM_HTML_MODE_COMPACT
        )

        view.mainTextView.movementMethod = InternalLinkMovementMethod { url ->
            when (url) {
                "#issue" -> {
                    safeView(getKoin().getProperty("issueReportingUrl")!!)
                    true
                }

                else ->
                    false
            }
        }
    }

    private fun initButtons() {
        view.continueButton.setOnClickListener {
            welcomeScreenPreferences.isWelcomeNoticeAccepted = true
            goToEnvConnection()
        }
    }

    private fun safeView(url: String) = tryOrNull {
        // Do not use internal webviewer here, as it may of course have issues too.
        startActivity(Intent(Intent.ACTION_VIEW).setData(url.toUri()))
    }
}

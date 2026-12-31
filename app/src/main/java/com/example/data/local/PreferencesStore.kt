package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DownloadQuality
import com.example.data.model.PaymentSettings
import com.example.data.model.PlaybackPreferences
import com.example.data.model.SupportSettings
import com.example.data.model.VideoQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kinoPrefsDataStore by preferencesDataStore(name = "kino_playback_prefs")

class PreferencesStore(private val context: Context) {
    private object Keys {
        val AUTOPLAY_NEXT = booleanPreferencesKey("autoplay_next")
        val SHOW_HD_BADGE = booleanPreferencesKey("show_hd_badge")
        val SHOW_PREVIEW_COUNTDOWN = booleanPreferencesKey("show_preview_countdown")
        val SEED_VERSION = intPreferencesKey("catalog_seed_version")
        val PLANS_CURRENCY_VERSION = intPreferencesKey("plans_currency_version")
        val LOGGED_IN_ACCOUNT_ID = intPreferencesKey("logged_in_account_id")
        val PAY_CURRENCY_CODE = stringPreferencesKey("pay_currency_code")
        val PAY_CURRENCY_SYMBOL = stringPreferencesKey("pay_currency_symbol")
        val PAY_UPI_ID = stringPreferencesKey("pay_upi_id")
        val PAY_PAYEE_NAME = stringPreferencesKey("pay_payee_name")
        val PAY_NOTE = stringPreferencesKey("pay_note")
        val PAY_SHOW_UPI = booleanPreferencesKey("pay_show_upi")
        val PAY_REQUIRE_APPROVAL = booleanPreferencesKey("pay_require_approval")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality_pref")
        val DOWNLOAD_QUALITY = stringPreferencesKey("download_quality_pref")
        val SUPPORT_EMAIL = stringPreferencesKey("support_email")
        val SUPPORT_TELEGRAM = stringPreferencesKey("support_telegram")
        val SUPPORT_YOUTUBE = stringPreferencesKey("support_youtube")
        val SUPPORT_INSTAGRAM = stringPreferencesKey("support_instagram")
        val SUPPORT_NOTE = stringPreferencesKey("support_note")
        val VERIFIED_EMAILS = stringSetPreferencesKey("verified_gmail_addresses")
        val CAPTIONS_ENABLED = booleanPreferencesKey("captions_enabled")
        val CAPTIONS_LANGUAGE = stringPreferencesKey("captions_language")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val preferences: Flow<PlaybackPreferences> = context.kinoPrefsDataStore.data.map { prefs ->
        PlaybackPreferences(
            autoplayNext = prefs[Keys.AUTOPLAY_NEXT] ?: true,
            showHdBadge = prefs[Keys.SHOW_HD_BADGE] ?: true,
            showPreviewCountdown = prefs[Keys.SHOW_PREVIEW_COUNTDOWN] ?: true
        )
    }

    val paymentSettings: Flow<PaymentSettings> = context.kinoPrefsDataStore.data.map { prefs ->
        PaymentSettings(
            currencyCode = prefs[Keys.PAY_CURRENCY_CODE] ?: "INR",
            currencySymbol = prefs[Keys.PAY_CURRENCY_SYMBOL] ?: "₹",
            upiId = prefs[Keys.PAY_UPI_ID] ?: "",
            payeeName = prefs[Keys.PAY_PAYEE_NAME] ?: "Donghua Hindi",
            paymentNote = prefs[Keys.PAY_NOTE] ?: "Scan the QR code or pay via UPI app, then enter your UTR reference to verify.",
            showUpiCheckout = prefs[Keys.PAY_SHOW_UPI] ?: true,
            requireAdminApproval = prefs[Keys.PAY_REQUIRE_APPROVAL] ?: true
        )
    }

    suspend fun savePaymentSettings(settings: PaymentSettings) {
        context.kinoPrefsDataStore.edit { prefs ->
            prefs[Keys.PAY_CURRENCY_CODE] = settings.currencyCode.trim().uppercase().ifEmpty { "INR" }
            prefs[Keys.PAY_CURRENCY_SYMBOL] = settings.currencySymbol.trim().ifEmpty { "₹" }
            prefs[Keys.PAY_UPI_ID] = settings.upiId.trim()
            prefs[Keys.PAY_PAYEE_NAME] = settings.payeeName.trim().ifEmpty { "Donghua Hindi" }
            prefs[Keys.PAY_NOTE] = settings.paymentNote.trim()
            prefs[Keys.PAY_SHOW_UPI] = settings.showUpiCheckout
            prefs[Keys.PAY_REQUIRE_APPROVAL] = settings.requireAdminApproval
        }
    }

    suspend fun getPlansCurrencyVersion(): Int =
        context.kinoPrefsDataStore.data.map { it[Keys.PLANS_CURRENCY_VERSION] ?: 0 }.first()

    suspend fun setPlansCurrencyVersion(version: Int) {
        context.kinoPrefsDataStore.edit { it[Keys.PLANS_CURRENCY_VERSION] = version }
    }

    suspend fun getSeedVersion(): Int =
        context.kinoPrefsDataStore.data.map { it[Keys.SEED_VERSION] ?: 0 }.first()

    suspend fun setSeedVersion(version: Int) {
        context.kinoPrefsDataStore.edit { it[Keys.SEED_VERSION] = version }
    }

    suspend fun setAutoplayNext(enabled: Boolean) {
        context.kinoPrefsDataStore.edit { it[Keys.AUTOPLAY_NEXT] = enabled }
    }

    suspend fun setShowHdBadge(enabled: Boolean) {
        context.kinoPrefsDataStore.edit { it[Keys.SHOW_HD_BADGE] = enabled }
    }

    val loggedInAccountId: Flow<Int?> = context.kinoPrefsDataStore.data.map { prefs ->
        val raw = prefs[Keys.LOGGED_IN_ACCOUNT_ID] ?: -1
        if (raw > 0) raw else null
    }

    suspend fun setLoggedInAccountId(accountId: Int?) {
        context.kinoPrefsDataStore.edit { it[Keys.LOGGED_IN_ACCOUNT_ID] = accountId ?: -1 }
    }

    suspend fun setShowPreviewCountdown(enabled: Boolean) {
        context.kinoPrefsDataStore.edit { it[Keys.SHOW_PREVIEW_COUNTDOWN] = enabled }
    }

    val videoQuality: Flow<VideoQuality> = context.kinoPrefsDataStore.data.map { prefs ->
        VideoQuality.fromName(prefs[Keys.VIDEO_QUALITY] ?: VideoQuality.AUTO.name)
    }

    suspend fun setVideoQuality(quality: VideoQuality) {
        context.kinoPrefsDataStore.edit { it[Keys.VIDEO_QUALITY] = quality.name }
    }

    val downloadQuality: Flow<DownloadQuality> = context.kinoPrefsDataStore.data.map { prefs ->
        DownloadQuality.fromName(prefs[Keys.DOWNLOAD_QUALITY] ?: DownloadQuality.HD_720P.name)
    }

    suspend fun setDownloadQuality(quality: DownloadQuality) {
        context.kinoPrefsDataStore.edit { it[Keys.DOWNLOAD_QUALITY] = quality.name }
    }

    val supportSettings: Flow<SupportSettings> = context.kinoPrefsDataStore.data.map { prefs ->
        SupportSettings(
            supportEmail = prefs[Keys.SUPPORT_EMAIL] ?: "",
            telegramHandle = prefs[Keys.SUPPORT_TELEGRAM] ?: "",
            youtubeHandle = prefs[Keys.SUPPORT_YOUTUBE] ?: "",
            instagramHandle = prefs[Keys.SUPPORT_INSTAGRAM] ?: "",
            supportNote = prefs[Keys.SUPPORT_NOTE]
                ?: "Need help with membership, payments, or playback? Reach us anytime."
        )
    }

    suspend fun saveSupportSettings(settings: SupportSettings) {
        context.kinoPrefsDataStore.edit { prefs ->
            prefs[Keys.SUPPORT_EMAIL] = settings.supportEmail.trim()
            prefs[Keys.SUPPORT_TELEGRAM] = settings.telegramHandle.trim()
            prefs[Keys.SUPPORT_YOUTUBE] = settings.youtubeHandle.trim()
            prefs[Keys.SUPPORT_INSTAGRAM] = settings.instagramHandle.trim()
            prefs[Keys.SUPPORT_NOTE] = settings.supportNote.trim()
                .ifEmpty { "Need help with membership, payments, or playback? Reach us anytime." }
        }
    }

    val verifiedEmails: Flow<Set<String>> = context.kinoPrefsDataStore.data.map { prefs ->
        (prefs[Keys.VERIFIED_EMAILS] ?: emptySet()).map { it.lowercase() }.toSet()
    }

    suspend fun markEmailVerified(email: String) {
        val clean = email.trim().lowercase()
        if (clean.isEmpty()) return
        context.kinoPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.VERIFIED_EMAILS] ?: emptySet()
            prefs[Keys.VERIFIED_EMAILS] = current + clean
        }
    }

    val captionsEnabled: Flow<Boolean> = context.kinoPrefsDataStore.data.map { prefs ->
        prefs[Keys.CAPTIONS_ENABLED] ?: false
    }

    suspend fun setCaptionsEnabled(enabled: Boolean) {
        context.kinoPrefsDataStore.edit { it[Keys.CAPTIONS_ENABLED] = enabled }
    }

    val captionsLanguage: Flow<String> = context.kinoPrefsDataStore.data.map { prefs ->
        prefs[Keys.CAPTIONS_LANGUAGE]?.takeIf { it.isNotBlank() } ?: "auto"
    }

    suspend fun setCaptionsLanguage(languageCode: String) {
        val clean = languageCode.trim().lowercase().ifEmpty { "auto" }
        context.kinoPrefsDataStore.edit { it[Keys.CAPTIONS_LANGUAGE] = clean }
    }

    val appLanguage: Flow<String> = context.kinoPrefsDataStore.data.map { prefs ->
        prefs[Keys.APP_LANGUAGE]?.takeIf { it.isNotBlank() } ?: "en"
    }

    suspend fun setAppLanguage(languageCode: String) {
        val clean = languageCode.trim().lowercase().ifEmpty { "en" }
        context.kinoPrefsDataStore.edit { it[Keys.APP_LANGUAGE] = clean }
    }
}

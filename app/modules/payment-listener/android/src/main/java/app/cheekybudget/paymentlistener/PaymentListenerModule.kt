package app.cheekybudget.paymentlistener

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import expo.modules.kotlin.exception.Exceptions
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class PaymentListenerModule : Module() {
  private val context: Context
    get() = appContext.reactContext ?: throw Exceptions.ReactContextLost()

  private val store: CapturedPaymentStore
    get() = CapturedPaymentStore(context)

  private val serviceComponent: ComponentName
    get() = ComponentName(context, PaymentNotificationService::class.java)

  override fun definition() = ModuleDefinition {
    Name("PaymentListener")

    Events(EVENT_CAPTURED)

    OnStartObserving(EVENT_CAPTURED) {
      PaymentNotificationService.onCaptured = { sendEvent(EVENT_CAPTURED, it.toMap()) }
    }

    OnStopObserving(EVENT_CAPTURED) {
      PaymentNotificationService.onCaptured = null
    }

    Function("hasAccess") {
      val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
      enabled.split(":").any { ComponentName.unflattenFromString(it) == serviceComponent }
    }

    Function("openAccessSettings") {
      val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
          .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, serviceComponent.flattenToString())
      } else {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
      }
      context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    Function("setWatchedPackages") { packages: List<String> ->
      store.watchedPackages = packages.toSet()
    }

    Function("getCaptured") {
      store.all().map { it.toMap() }
    }

    Function("clearCaptured") { ids: List<String> ->
      store.remove(ids)
    }
  }

  private companion object {
    const val EVENT_CAPTURED = "onPaymentCaptured"
  }
}

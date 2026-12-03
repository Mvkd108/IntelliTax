package app.cheekybudget.paymentlistener

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class PaymentNotificationService : NotificationListenerService() {
  override fun onNotificationPosted(sbn: StatusBarNotification) {
    val store = CapturedPaymentStore(this)
    if (sbn.packageName !in store.watchedPackages) return

    val extras = sbn.notification.extras
    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
    val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
      ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
    if (!MONEY.containsMatchIn("$title $text")) return

    val payment = CapturedPayment(
      id = "${sbn.packageName}:${sbn.postTime}:${sbn.id}",
      packageName = sbn.packageName,
      title = title,
      text = text,
      postedAt = sbn.postTime
    )
    store.add(payment)
    onCaptured?.invoke(payment)
  }

  companion object {
    private val MONEY = Regex("""(₹|rs\.?|inr)\s?\d""", RegexOption.IGNORE_CASE)

    @Volatile
    var onCaptured: ((CapturedPayment) -> Unit)? = null
  }
}

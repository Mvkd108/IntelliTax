package app.cheekybudget.paymentlistener

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CapturedPayment(
  val id: String,
  val packageName: String,
  val title: String,
  val text: String,
  val postedAt: Long
) {
  fun toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("packageName", packageName)
    .put("title", title)
    .put("text", text)
    .put("postedAt", postedAt)

  fun toMap(): Map<String, Any> = mapOf(
    "id" to id,
    "packageName" to packageName,
    "title" to title,
    "text" to text,
    "postedAt" to postedAt.toDouble()
  )

  companion object {
    fun fromJson(json: JSONObject) = CapturedPayment(
      id = json.getString("id"),
      packageName = json.getString("packageName"),
      title = json.optString("title"),
      text = json.optString("text"),
      postedAt = json.getLong("postedAt")
    )
  }
}

class CapturedPaymentStore(context: Context) {
  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  var watchedPackages: Set<String>
    get() = prefs.getStringSet(KEY_PACKAGES, emptySet()) ?: emptySet()
    set(value) = prefs.edit().putStringSet(KEY_PACKAGES, value.toSet()).apply()

  @Synchronized
  fun all(): List<CapturedPayment> {
    val array = JSONArray(prefs.getString(KEY_QUEUE, "[]"))
    return (0 until array.length()).map { CapturedPayment.fromJson(array.getJSONObject(it)) }
  }

  @Synchronized
  fun add(payment: CapturedPayment) {
    val queue = all().filterNot { it.id == payment.id } + payment
    save(queue.takeLast(MAX_QUEUE))
  }

  @Synchronized
  fun remove(ids: Collection<String>) {
    val drop = ids.toSet()
    save(all().filterNot { it.id in drop })
  }

  private fun save(queue: List<CapturedPayment>) {
    val array = JSONArray()
    queue.forEach { array.put(it.toJson()) }
    prefs.edit().putString(KEY_QUEUE, array.toString()).apply()
  }

  private companion object {
    const val PREFS_NAME = "cheeky_payment_listener"
    const val KEY_QUEUE = "queue"
    const val KEY_PACKAGES = "packages"
    const val MAX_QUEUE = 200
  }
}

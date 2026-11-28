package com.example.ticketassist

import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveRequest
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.widget.RemoteViews

/** 模擬フォーム(自アプリ)専用の AutofillService。個人情報はログに出さない。 */
class PocAutofillService : AutofillService() {

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: CancellationSignal,
        callback: FillCallback,
    ) {
        val structure = request.fillContexts.lastOrNull()?.structure
        val policy = PackagePolicy(packageName)
        if (structure == null || !policy.isAllowed(structure.activityComponent?.packageName)) {
            callback.onSuccess(null) // 対象外アプリには何も返さない
            return
        }

        val targets = mutableListOf<Pair<AutofillId, FieldType>>()
        for (i in 0 until structure.windowNodeCount) {
            collect(structure.getWindowNodeAt(i).rootViewNode, targets)
        }
        if (targets.isEmpty()) { callback.onSuccess(null); return }

        val profile = runCatching { Services.repository(this).load() }.getOrNull()
        if (profile == null) { callback.onSuccess(null); return }

        // ラベルは固定文言(個人情報を表示しない)
        val presentation = RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, "登録情報で自動入力")
        }
        @Suppress("DEPRECATION")
        val builder = Dataset.Builder(presentation)
        var count = 0
        for ((id, type) in targets) {
            val v = profile.valueFor(type) ?: continue // 未登録項目は設定しない
            @Suppress("DEPRECATION")
            builder.setValue(id, AutofillValue.forText(v))
            count++
        }
        if (count == 0) { callback.onSuccess(null); return }
        callback.onSuccess(FillResponse.Builder().addDataset(builder.build()).build())
    }

    private fun collect(node: android.app.assist.AssistStructure.ViewNode, out: MutableList<Pair<AutofillId, FieldType>>) {
        val id = node.autofillId
        if (id != null) {
            FieldClassifier.classify(node.autofillHints?.toList(), node.idEntry)?.let { out += id to it }
        }
        for (i in 0 until node.childCount) collect(node.getChildAt(i), out)
    }

    // 保存機能は PoC の範囲外
    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) = callback.onSuccess()
}

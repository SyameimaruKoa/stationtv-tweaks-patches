package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV

val clarifySettingDescriptionsPatch = patch(
    name = "Clarify setting descriptions",
    description = "Rewrites unclear stock setting descriptions and labels in plain Japanese.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        val replacements = mapOf(
            "label_video_decode_setting_description" to
                "映像デコードの方式を選びます。高画質は横の解像度を落とさずデコードします（動作が重くなります）。",
            "label_select_video_decode_soft_1" to
                "ソフトウェアデコード（軽量：横の解像度 半分）",
            "label_select_video_decode_soft_2" to
                "ソフトウェアデコード（高画質：横の解像度 フル）",
            "label_segment_change_setting_description" to
                "受信する放送（ワンセグ／フルセグ）を選びます。ワンセグだけにするとバッテリーを節約できます。",
            "label_terminal_unique_setting_description" to
                "映像表示の機種別プリセットを切り替えます。通常は「設定1（標準）」のままで問題ありません。",
            "label_terminal_unique_ui_setting_description" to
                "UI表示の機種別プリセットを切り替えます。通常は「設定1（標準）」のままで問題ありません。",
            "label_cas_information_description" to
                "フルセグ受信で記録されたCAS情報を初期化します。通常は操作不要です。"
        )
        resourceXml("res/values-ja/strings.xml").use { xml ->
            xml.elements("string").forEach { element ->
                replacements[element.attribute("name")]?.let { element.text = it }
            }
        }
    }
}

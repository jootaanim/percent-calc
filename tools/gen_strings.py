#!/usr/bin/env python3
"""초간단 퍼센트 계산기 — 10개 언어 문자열 리소스 생성기.

기본(values/strings.xml)은 영어(en). 지원 로케일:
ko, ja, zh-TW, es, pt-BR, de, fr, id(in), vi
"""
import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

LOCALES = ["en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi"]
DIRS = {
    "en": "values",
    "ko": "values-ko",
    "ja": "values-ja",
    "zh-TW": "values-zh-rTW",
    "es": "values-es",
    "pt-BR": "values-pt-rBR",
    "de": "values-de",
    "fr": "values-fr",
    "id": "values-in",
    "vi": "values-vi",
}

# (key, {locale: text}) — "en" 이 없으면 모든 로케일에 같은 값 사용(숫자·기호).
S = []


def add(key, en, ko, ja, zh, es, pt, de, fr, idn, vi):
    S.append((key, {
        "en": en, "ko": ko, "ja": ja, "zh-TW": zh, "es": es,
        "pt-BR": pt, "de": de, "fr": fr, "id": idn, "vi": vi,
    }))


# ── 앱 · 탭 · 공통 ─────────────────────────────────────────────
add("app_name",
    "Simple Percentage Calculator", "초간단 퍼센트 계산기", "シンプルパーセント計算機",
    "簡易百分比計算機", "Calculadora de Porcentajes", "Calculadora de Porcentagem",
    "Einfacher Prozentrechner", "Calculateur de Pourcentage",
    "Kalkulator Persen Sederhana", "Máy tính Phần trăm Đơn giản")
add("tab_calc", "Calculate", "계산", "計算", "計算", "Calcular", "Calcular", "Rechnen", "Calculer", "Hitung", "Tính")
add("tab_history", "History", "기록", "履歴", "紀錄", "Historial", "Histórico", "Verlauf", "Historique", "Riwayat", "Lịch sử")
add("tab_more", "More", "더보기", "その他", "更多", "Más", "Mais", "Mehr", "Plus", "Lainnya", "Thêm")
add("btn_info_desc", "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
    "Contacto e información de la app", "Contato e informações do app", "Kontakt & App-Info",
    "Contact et infos de l'appli", "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
add("back_desc", "Back", "뒤로", "戻る", "返回", "Atrás", "Voltar", "Zurück", "Retour", "Kembali", "Quay lại")

# ── 6가지 모드 ───────────────────────────────────────────────
add("mode_discount", "Discount", "할인·세일", "割引・セール", "折扣・特價", "Descuento", "Desconto",
    "Rabatt", "Remise", "Diskon", "Giảm giá")
add("mode_ratio", "Ratio (%)", "비율(%)", "割合(%)", "比例(%)", "Proporción (%)", "Proporção (%)",
    "Anteil (%)", "Proportion (%)", "Rasio (%)", "Tỷ lệ (%)")
add("mode_change", "Change %", "증감률", "増減率", "增減率", "Variación %", "Variação %",
    "Änderung %", "Variation %", "Perubahan %", "Tỷ lệ thay đổi")
add("mode_x_of_y", "X% of Y", "X의 Y%", "XのY%", "X的Y%", "X% de Y", "X% de Y",
    "X % von Y", "X % de Y", "X% dari Y", "X% của Y")
add("mode_reverse", "Reverse price", "역산·원가", "逆算・元の価格", "反推・原價", "Precio original",
    "Preço original", "Rückrechnung", "Prix d'origine", "Hitung balik", "Tính ngược")
add("mode_breakeven", "Break-even", "본전 수익률", "元本回復率", "回本收益率", "Recuperación",
    "Recuperação", "Break-even", "Retour à l'équilibre", "Impas", "Hòa vốn")

add("desc_discount", "See the final price and how much you save after a discount.",
    "할인 후 최종 가격과 절약액을 계산해요.",
    "割引後の最終価格と節約額を計算します。",
    "計算折扣後的最終價格與省下的金額。",
    "Calcula el precio final y cuánto ahorras tras el descuento.",
    "Calcule o preço final e quanto você economiza após o desconto.",
    "Berechne den Endpreis und wie viel du beim Rabatt sparen.",
    "Calculez le prix final et l'économie réalisée après la remise.",
    "Hitung harga akhir dan penghematan setelah diskon.",
    "Tính giá cuối cùng và số tiền tiết kiệm sau khi giảm giá.")
add("desc_ratio", "Find out what percentage A is of B.",
    "A가 B의 몇 %인지 알려드려요.",
    "AがBの何%にあたるかを計算します。",
    "算出 A 是 B 的百分之幾。",
    "Descubre qué porcentaje es A respecto a B.",
    "Descubra qual porcentagem A representa de B.",
    "Finde heraus, wie viel Prozent A von B sind.",
    "Découvrez quel pourcentage A représente par rapport à B.",
    "Cari tahu berapa persen A dari B.",
    "Cho biết A bằng bao nhiêu phần trăm của B.")
add("desc_change", "See how much something rose or fell from A to B.",
    "A에서 B로 얼마나 오르거나 내렸는지 알려드려요.",
    "AからBへどれだけ上がったか下がったかを計算します。",
    "看出從 A 到 B 上升或下降了多少。",
    "Mira cuánto subió o bajó de A a B.",
    "Veja quanto subiu ou caiu de A para B.",
    "Sieh, um wie viel etwas von A auf B gestiegen oder gefallen ist.",
    "Voyez de combien cela a augmenté ou baissé de A à B.",
    "Lihat berapa naik atau turunnya dari A ke B.",
    "Xem từ A đến B đã tăng hay giảm bao nhiêu.")
add("desc_x_of_y", "Get the value of a percentage plus the amount after +A% and -A%.",
    "기준값의 퍼센트 금액과 +A%·-A% 결과를 함께 보여드려요.",
    "基準値の何%かの金額と、+A%・-A%後の金額を一緒に表示します。",
    "同時顯示基準值的百分比金額，以及 +A%、-A% 後的結果。",
    "Obtén el porcentaje de un valor y también el resultado tras +A % y -A %.",
    "Veja o valor da porcentagem e também o resultado após +A% e -A%.",
    "Zeig den Prozentwert sowie das Ergebnis nach +A % und -A %.",
    "Obtenez la valeur du pourcentage ainsi que le montant après +A % et -A %.",
    "Dapatkan nilai persentasenya sekaligus hasil setelah +A% dan -A%.",
    "Xem giá trị phần trăm cùng kết quả sau khi +A% và -A%.")
add("desc_reverse", "Work backward from a final price to the original before discount or tax.",
    "할인·부가세가 포함된 최종 가격에서 원래 가격을 거꾸로 계산해요.",
    "割引・消費税込みの最終価格から元の価格を逆算します。",
    "從含折扣或稅金的最終價格，反推原本的價格。",
    "Calcula hacia atrás desde un precio final hasta el original antes del descuento o impuesto.",
    "Calcule de volta do preço final ao original antes do desconto ou imposto.",
    "Rechne vom Endpreis zurück zum ursprünglichen Preis vor Rabatt oder Steuer.",
    "Remontez du prix final au prix d'origine avant remise ou taxe.",
    "Hitung mundur dari harga akhir ke harga awal sebelum diskon atau pajak.",
    "Tính ngược từ giá cuối cùng về giá ban đầu trước khi giảm giá hoặc tính thuế.")
add("desc_breakeven", "See what gain is needed to recover a loss.",
    "손실을 회복하려면 몇 % 올라야 하는지 알려드려요.",
    "損失を取り戻すには何%上がる必要があるかを計算します。",
    "告訴您要彌補虧損需要上漲多少百分比。",
    "Mira cuánto porcentaje de subida necesitas para recuperar una pérdida.",
    "Veja qual alta é necessária para recuperar uma perda.",
    "Sieh, wie viel Prozent Plus nötig sind, um einen Verlust auszugleichen.",
    "Voyez quelle hausse est nécessaire pour récupérer une perte.",
    "Lihat berapa persen kenaikan yang diperlukan untuk menutup kerugian.",
    "Xem cần tăng bao nhiêu phần trăm để bù lại khoản lỗ.")

# ── 입력 ────────────────────────────────────────────────────
add("label_original_price", "Original price", "원래 가격", "元の価格", "原價", "Precio original",
    "Preço original", "Ursprünglicher Preis", "Prix d'origine", "Harga awal", "Giá ban đầu")
add("label_discount_percent", "Discount (%)", "할인율 (%)", "割引率 (%)", "折扣率 (%)", "Descuento (%)",
    "Desconto (%)", "Rabatt (%)", "Remise (%)", "Diskon (%)", "Giảm giá (%)")
add("label_extra_discount", "Extra discount", "추가 할인", "追加割引", "額外折扣", "Descuento adicional",
    "Desconto extra", "Zusätzlicher Rabatt", "Remise supplémentaire", "Diskon tambahan", "Giảm giá thêm")
add("label_extra_discount_percent", "Extra discount (%)", "추가 할인율 (%)", "追加割引率 (%)", "額外折扣率 (%)",
    "Descuento adicional (%)", "Desconto extra (%)", "Zusätzlicher Rabatt (%)",
    "Remise supplémentaire (%)", "Diskon tambahan (%)", "Giảm giá thêm (%)")
add("label_ratio_a", "A (value to compare)", "A (비교할 값)", "A（比べる値）", "A（要比較的值）",
    "A (valor a comparar)", "A (valor a comparar)", "A (zu vergleichender Wert)",
    "A (valeur à comparer)", "A (nilai yang dibandingkan)", "A (giá trị cần so sánh)")
add("label_ratio_b", "B (base value)", "B (기준값)", "B（基準値）", "B（基準值）", "B (valor base)",
    "B (valor base)", "B (Grundwert)", "B (valeur de référence)", "B (nilai acuan)", "B (giá trị gốc)")
add("label_change_a", "Before (A)", "변경 전 (A)", "変更前 (A)", "變更前 (A)", "Antes (A)", "Antes (A)",
    "Vorher (A)", "Avant (A)", "Sebelum (A)", "Trước (A)")
add("label_change_b", "After (B)", "변경 후 (B)", "変更後 (B)", "變更後 (B)", "Después (B)", "Depois (B)",
    "Nachher (B)", "Après (B)", "Sesudah (B)", "Sau (B)")
add("label_base_value", "Base value (B)", "기준값 (B)", "基準値 (B)", "基準值 (B)", "Valor base (B)",
    "Valor base (B)", "Grundwert (B)", "Valeur de référence (B)", "Nilai acuan (B)", "Giá trị gốc (B)")
add("label_percent", "Percentage (A%)", "퍼센트 (A%)", "パーセント (A%)", "百分比 (A%)", "Porcentaje (A %)",
    "Porcentagem (A%)", "Prozent (A %)", "Pourcentage (A %)", "Persen (A%)", "Phần trăm (A%)")
add("label_final_price", "Final price", "최종 가격", "最終価格", "最終價格", "Precio final", "Preço final",
    "Endpreis", "Prix final", "Harga akhir", "Giá cuối cùng")
add("label_vat_percent", "Tax rate (%)", "부가세율 (%)", "消費税率 (%)", "稅率 (%)", "Tasa de impuesto (%)",
    "Alíquota de imposto (%)", "Steuersatz (%)", "Taux de taxe (%)", "Tarif pajak (%)", "Thuế suất (%)")
add("label_loss_percent", "Loss (%)", "손실률 (%)", "損失率 (%)", "虧損率 (%)", "Pérdida (%)", "Perda (%)",
    "Verlust (%)", "Perte (%)", "Kerugian (%)", "Mức lỗ (%)")
add("hint_amount", "Enter amount (e.g. 50,000)", "금액 입력 (예: 50,000)", "金額を入力（例: 50,000）",
    "輸入金額（例：50,000）", "Importe (ej. 50.000)", "Valor (ex.: 50.000)", "Betrag (z. B. 50.000)",
    "Montant (ex. 50 000)", "Jumlah (contoh: 50.000)", "Nhập số tiền (VD: 50.000)")
add("hint_percent", "Enter percent (e.g. 20)", "퍼센트 입력 (예: 20)", "パーセントを入力（例: 20）",
    "輸入百分比（例：20）", "Porcentaje (ej. 20)", "Porcentagem (ex.: 20)", "Prozent (z. B. 20)",
    "Pourcentage (ex. 20)", "Persen (contoh: 20)", "Nhập phần trăm (VD: 20)")
add("hint_value", "Enter value (e.g. 200)", "값 입력 (예: 200)", "値を入力（例: 200）", "輸入數值（例：200）",
    "Valor (ej. 200)", "Valor (ex.: 200)", "Wert (z. B. 200)", "Valeur (ex. 200)", "Nilai (contoh: 200)",
    "Nhập giá trị (VD: 200)")
add("hint_loss", "Enter loss (e.g. 20)", "손실률 입력 (예: 20)", "損失率を入力（例: 20）", "輸入虧損率（例：20）",
    "Pérdida (ej. 20)", "Perda (ex.: 20)", "Verlust (z. B. 20)", "Perte (ex. 20)", "Kerugian (contoh: 20)",
    "Nhập mức lỗ (VD: 20)")
add("reverse_vat", "Incl. tax", "부가세 포함", "税込み", "含稅", "Con impuesto", "Com imposto",
    "Inkl. Steuer", "Taxe incluse", "Termasuk pajak", "Đã gồm thuế")
add("reverse_discount", "After discount", "할인 후", "割引後", "折扣後", "Tras descuento", "Após desconto",
    "Nach Rabatt", "Après remise", "Setelah diskon", "Sau giảm giá")
add("presets_label", "Quick pick", "빠른 선택", "クイック選択", "快速選擇", "Acceso rápido", "Escolha rápida",
    "Schnellauswahl", "Choix rapide", "Pilihan cepat", "Chọn nhanh")
add("decimals_label", "Decimal places", "소수점 자릿수", "小数点以下の桁数", "小數位數", "Decimales",
    "Casas decimais", "Dezimalstellen", "Décimales", "Jumlah desimal", "Số chữ số thập phân")

# ── 결과 ────────────────────────────────────────────────────
add("result_empty_title", "Enter a number to calculate right away", "값을 입력하면 바로 계산돼요",
    "値を入力するとすぐに計算します", "輸入數值就會立即計算", "Escribe un número y se calcula al instante",
    "Digite um número e o cálculo aparece na hora", "Gib eine Zahl ein und das Ergebnis erscheint sofort",
    "Saisissez un nombre pour calculer instantanément", "Masukkan angka dan langsung dihitung",
    "Nhập số là kết quả tính ngay")
add("result_empty_sub", "Results update as you type", "입력하는 즉시 결과가 바뀌어요",
    "入力と同時に結果が変わります", "邊輸入邊即時更新結果", "El resultado cambia mientras escribes",
    "O resultado muda enquanto você digita", "Das Ergebnis ändert sich beim Tippen",
    "Le résultat se met à jour pendant la saisie", "Hasil berubah saat Anda mengetik",
    "Kết quả thay đổi ngay khi bạn nhập")
add("result_final_price", "Final price", "최종 가격", "最終価格", "最終價格", "Precio final", "Preço final",
    "Endpreis", "Prix final", "Harga akhir", "Giá cuối cùng")
add("result_saved", "You save", "절약액", "節約額", "省下的金額", "Ahorras", "Você economiza", "Du sparst",
    "Vous économisez", "Hemat", "Tiết kiệm")
add("result_ratio", "Percentage", "비율", "割合", "比例", "Porcentaje", "Porcentagem", "Anteil", "Pourcentage",
    "Persentase", "Tỷ lệ")
add("result_change", "Change", "증감률", "増減率", "增減率", "Variación", "Variação", "Änderung", "Variation",
    "Perubahan", "Mức thay đổi")
add("result_up", "Up", "상승", "上昇", "上升", "Sube", "Alta", "Gestiegen", "Hausse", "Naik", "Tăng")
add("result_down", "Down", "하락", "下落", "下降", "Baja", "Baixa", "Gefallen", "Baisse", "Turun", "Giảm")
add("result_no_change", "No change", "변동 없음", "変化なし", "無變化", "Sin cambios", "Sem mudança",
    "Unverändert", "Aucun changement", "Tidak berubah", "Không đổi")
add("result_difference", "Difference", "차이", "差額", "差額", "Diferencia", "Diferença", "Differenz",
    "Différence", "Selisih", "Chênh lệch")
add("x_of_y_label", "%2$s%% of %1$s", "%1$s의 %2$s%%", "%1$sの%2$s%%", "%1$s 的 %2$s%%",
    "%2$s %% de %1$s", "%2$s%% de %1$s", "%2$s %% von %1$s", "%2$s %% de %1$s", "%2$s%% dari %1$s",
    "%2$s%% của %1$s")
add("break_plus_fmt", "+%1$s%% (increased)", "+%1$s%% 증가 후 금액", "+%1$s%% 増加後の金額",
    "增加 +%1$s%% 後的金額", "Tras +%1$s%%", "Após +%1$s%%", "Nach +%1$s %%", "Après +%1$s %%",
    "Setelah +%1$s%%", "Sau khi tăng +%1$s%%")
add("break_minus_fmt", "-%1$s%% (decreased)", "-%1$s%% 감소 후 금액", "-%1$s%% 減少後の金額",
    "減少 -%1$s%% 後的金額", "Tras -%1$s%%", "Após -%1$s%%", "Nach -%1$s %%", "Après -%1$s %%",
    "Setelah -%1$s%%", "Sau khi giảm -%1$s%%")
add("label_supply_price", "Price before tax", "공급가 (원래 가격)", "税抜価格（元の価格）", "未稅價（原始價格）",
    "Precio sin impuesto", "Preço sem imposto", "Preis ohne Steuer", "Prix hors taxe",
    "Harga sebelum pajak", "Giá trước thuế")
add("label_original_from_discount", "Original price (list)", "원래 가격 (정가)", "元の価格（定価）",
    "原價（定價）", "Precio original (tarifa)", "Preço original (tabela)", "Originalpreis (Listenpreis)",
    "Prix d'origine (catalogue)", "Harga awal (daftar)", "Giá gốc (niêm yết)")
add("row_vat_amount", "Tax amount", "부가세", "消費税額", "稅額", "Impuesto", "Imposto", "Steuerbetrag",
    "Montant de la taxe", "Jumlah pajak", "Tiền thuế")
add("row_total_amount", "Total", "합계", "合計", "合計", "Total", "Total", "Summe", "Total", "Total", "Tổng cộng")
add("row_discount_amount", "Discount amount", "할인액", "割引額", "折扣金額", "Descuento", "Valor do desconto",
    "Rabattbetrag", "Montant de la remise", "Jumlah diskon", "Tiền giảm giá")
add("row_final_price", "Final price", "최종 가격", "最終価格", "最終價格", "Precio final", "Preço final",
    "Endpreis", "Prix final", "Harga akhir", "Giá cuối cùng")
add("result_breakeven", "Gain needed to recover", "원금 회복에 필요한 상승률", "元本回復に必要な上昇率",
    "回本所需的漲幅", "Subida necesaria para recuperar", "Alta necessária para recuperar",
    "Nötiger Anstieg zum Ausgleich", "Hausse nécessaire pour récupérer", "Kenaikan untuk balik modal",
    "Mức tăng cần để gỡ vốn")
add("row_loss_rate", "Loss", "손실률", "損失率", "虧損率", "Pérdida", "Perda", "Verlust", "Perte",
    "Kerugian", "Mức lỗ")
add("row_remaining", "Remaining of 100", "손실 후 남은 원금", "損失後に残る元本", "虧損後剩餘本金",
    "Capital restante (de 100)", "Capital restante (de 100)", "Verbleibendes Kapital (von 100)",
    "Capital restant (sur 100)", "Sisa modal (dari 100)", "Vốn còn lại (trên 100)")
add("breakeven_hint", "Recovering a loss takes a bigger gain than the loss itself. Tap an example to calculate it.",
    "손실을 회복하려면 손실률보다 더 큰 상승률이 필요해요. 예시를 눌러 바로 계산해 볼 수 있어요.",
    "損失を取り戻すには、損失率より大きな上昇率が必要です。例を押すとすぐに計算できます。",
    "要彌補虧損，需要比虧損率更高的漲幅。點選範例即可立即計算。",
    "Recuperar una pérdida exige una subida mayor que la pérdida. Toca un ejemplo para calcularlo.",
    "Recuperar uma perda exige uma alta maior que a própria perda. Toque num exemplo para calcular.",
    "Einen Verlust auszugleichen erfordert einen größeren Anstieg als der Verlust. Tippe auf ein Beispiel.",
    "Récupérer une perte demande une hausse plus forte que la perte elle-même. Touchez un exemple pour calculer.",
    "Menutup kerugian butuh kenaikan yang lebih besar dari kerugiannya. Ketuk contoh untuk menghitung.",
    "Để gỡ khoản lỗ cần mức tăng lớn hơn chính khoản lỗ. Chạm ví dụ để tính ngay.")
add("example_fmt", "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%",
    "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%",
    "%1$s%% → +%2$s%%", "%1$s%% → +%2$s%%")

# ── 오류 ────────────────────────────────────────────────────
add("err_division_zero", "Cannot divide by zero", "0으로 나눌 수 없어요", "0では割れません", "不能除以 0",
    "No se puede dividir entre 0", "Não é possível dividir por zero", "Durch 0 kann nicht geteilt werden",
    "Impossible de diviser par zéro", "Tidak bisa dibagi nol", "Không thể chia cho 0")
add("err_invalid_number", "Please check the number", "숫자를 다시 확인해 주세요", "数字をもう一度確認してください",
    "請再確認數字", "Revisa el número", "Confira o número", "Bitte prüfe die Zahl", "Vérifiez le nombre",
    "Periksa kembali angkanya", "Vui lòng kiểm tra lại số")
add("err_discount_over_100", "Discount must be under 100%", "할인율은 100% 미만이어야 해요",
    "割引率は100%未満にしてください", "折扣率必須低於 100%", "El descuento debe ser menor que 100 %",
    "O desconto deve ser menor que 100%", "Der Rabatt muss unter 100 % liegen",
    "La remise doit être inférieure à 100 %", "Diskon harus kurang dari 100%",
    "Mức giảm giá phải dưới 100%")
add("err_vat_min", "Tax rate must be greater than -100%", "부가세율은 -100%보다 커야 해요",
    "税率は-100%より大きくしてください", "稅率必須大於 -100%", "La tasa debe ser mayor que -100 %",
    "A alíquota deve ser maior que -100%", "Der Steuersatz muss größer als -100 % sein",
    "Le taux doit être supérieur à -100 %", "Tarif pajak harus lebih dari -100%",
    "Thuế suất phải lớn hơn -100%")
add("err_breakeven_full", "A loss of 100% or more cannot be recovered", "손실률이 100% 이상이면 회복할 수 없어요",
    "損失率が100%以上なら取り戻せません", "虧損率達 100% 以上就無法回本", "Una pérdida del 100 % o más no se puede recuperar",
    "Uma perda de 100% ou mais não pode ser recuperada", "Ein Verlust von 100 % oder mehr ist nicht ausgleichbar",
    "Une perte de 100 % ou plus ne peut pas être récupérée", "Kerugian 100% atau lebih tidak bisa dipulihkan",
    "Lỗ từ 100% trở lên thì không thể gỡ lại")
add("err_breakeven_negative", "Loss must be 0% or more", "손실률은 0% 이상이어야 해요",
    "損失率は0%以上にしてください", "虧損率必須為 0% 以上", "La pérdida debe ser 0 % o más",
    "A perda deve ser 0% ou mais", "Der Verlust muss 0 % oder mehr sein",
    "La perte doit être de 0 % ou plus", "Kerugian harus 0% atau lebih", "Mức lỗ phải từ 0% trở lên")

# ── 동작 ────────────────────────────────────────────────────
add("btn_copy", "Copy", "복사", "コピー", "複製", "Copiar", "Copiar", "Kopieren", "Copier", "Salin", "Sao chép")
add("btn_save", "Save to history", "기록에 저장", "履歴に保存", "儲存到紀錄", "Guardar en historial",
    "Salvar no histórico", "Im Verlauf speichern", "Enregistrer dans l'historique", "Simpan ke riwayat",
    "Lưu vào lịch sử")
add("snack_copied", "Result copied", "결과를 복사했어요", "結果をコピーしました", "已複製結果",
    "Resultado copiado", "Resultado copiado", "Ergebnis kopiert", "Résultat copié", "Hasil disalin",
    "Đã sao chép kết quả")
add("snack_saved", "Saved to history", "기록에 저장했어요", "履歴に保存しました", "已儲存到紀錄",
    "Guardado en el historial", "Salvo no histórico", "Im Verlauf gespeichert",
    "Enregistré dans l'historique", "Disimpan ke riwayat", "Đã lưu vào lịch sử")
add("snack_nothing_to_copy", "There is no result to copy", "복사할 결과가 없어요", "コピーできる結果がありません",
    "沒有可複製的結果", "No hay resultado para copiar", "Não há resultado para copiar",
    "Kein Ergebnis zum Kopieren", "Aucun résultat à copier", "Tidak ada hasil untuk disalin",
    "Chưa có kết quả để sao chép")
add("snack_nothing_to_save", "There is no result to save", "저장할 결과가 없어요", "保存できる結果がありません",
    "沒有可儲存的結果", "No hay resultado para guardar", "Não há resultado para salvar",
    "Kein Ergebnis zum Speichern", "Aucun résultat à enregistrer", "Tidak ada hasil untuk disimpan",
    "Chưa có kết quả để lưu")

# ── 기록 ────────────────────────────────────────────────────
add("history_subtitle", "Tap a saved calculation to load it again.",
    "저장한 계산을 눌러 다시 불러올 수 있어요.",
    "保存した計算をタップすると、もう一度呼び出せます。",
    "點選儲存的計算即可重新載入。",
    "Toca un cálculo guardado para volver a cargarlo.",
    "Toque em um cálculo salvo para carregá-lo de novo.",
    "Tippe auf eine gespeicherte Rechnung, um sie erneut zu laden.",
    "Touchez un calcul enregistré pour le recharger.",
    "Ketuk perhitungan tersimpan untuk memuatnya kembali.",
    "Chạm vào phép tính đã lưu để tải lại.")
add("history_count_fmt", "%1$d saved · up to 100", "총 %1$d건 · 최대 100건", "%1$d件保存 · 最大100件",
    "已儲存 %1$d 筆 · 最多 100 筆", "%1$d guardados · hasta 100", "%1$d salvos · até 100",
    "%1$d gespeichert · bis zu 100", "%1$d enregistrés · jusqu'à 100", "%1$d tersimpan · hingga 100",
    "Đã lưu %1$d · tối đa 100")
add("btn_clear_all", "Clear all", "전체 삭제", "すべて削除", "全部刪除", "Borrar todo", "Excluir tudo",
    "Alle löschen", "Tout effacer", "Hapus semua", "Xóa tất cả")
add("history_empty_title", "No saved calculations yet", "아직 저장한 계산이 없어요",
    "まだ保存した計算がありません", "還沒有儲存的計算", "Aún no hay cálculos guardados",
    "Ainda não há cálculos salvos", "Noch keine gespeicherten Rechnungen",
    "Aucun calcul enregistré pour l'instant", "Belum ada perhitungan tersimpan",
    "Chưa có phép tính nào được lưu")
add("history_empty_sub", "Tap “Save to history” below a result and it will show up here.",
    "계산 결과 아래 ‘기록에 저장’을 누르면 여기에 차곡차곡 쌓여요.",
    "計算結果の下にある「履歴に保存」を押すと、ここにたまっていきます。",
    "按下計算結果下方的「儲存到紀錄」，就會出現在這裡。",
    "Toca «Guardar en historial» debajo de un resultado y aparecerá aquí.",
    "Toque em “Salvar no histórico” abaixo do resultado e ele aparece aqui.",
    "Tippe unter einem Ergebnis auf „Im Verlauf speichern“, dann erscheint es hier.",
    "Touchez « Enregistrer dans l'historique » sous un résultat et il apparaîtra ici.",
    "Ketuk “Simpan ke riwayat” di bawah hasil dan akan muncul di sini.",
    "Nhấn “Lưu vào lịch sử” bên dưới kết quả và nó sẽ hiện ở đây.")
add("dialog_clear_history_title", "Delete all history?", "기록을 모두 삭제할까요?", "履歴をすべて削除しますか？",
    "要刪除全部紀錄嗎？", "¿Borrar todo el historial?", "Excluir todo o histórico?", "Gesamten Verlauf löschen?",
    "Effacer tout l'historique ?", "Hapus semua riwayat?", "Xóa toàn bộ lịch sử?")
add("dialog_clear_history_msg", "All %1$d saved calculations will be deleted and cannot be restored.",
    "저장된 계산 %1$d건이 모두 삭제되며 되돌릴 수 없어요.",
    "保存された計算%1$d件がすべて削除され、元に戻せません。",
    "已儲存的 %1$d 筆計算將全部刪除，且無法復原。",
    "Se borrarán los %1$d cálculos guardados y no se podrán recuperar.",
    "Os %1$d cálculos salvos serão excluídos e não poderão ser recuperados.",
    "Alle %1$d gespeicherten Rechnungen werden gelöscht und können nicht wiederhergestellt werden.",
    "Les %1$d calculs enregistrés seront supprimés et ne pourront pas être récupérés.",
    "Semua %1$d perhitungan tersimpan akan dihapus dan tidak bisa dikembalikan.",
    "Toàn bộ %1$d phép tính đã lưu sẽ bị xóa và không thể khôi phục.")
add("snack_history_deleted", "Removed from history", "기록에서 삭제했어요", "履歴から削除しました",
    "已從紀錄中刪除", "Eliminado del historial", "Removido do histórico", "Aus dem Verlauf entfernt",
    "Supprimé de l'historique", "Dihapus dari riwayat", "Đã xóa khỏi lịch sử")
add("snack_history_cleared", "All history cleared", "기록을 모두 삭제했어요", "履歴をすべて削除しました",
    "已清除全部紀錄", "Historial borrado por completo", "Histórico todo excluído", "Gesamter Verlauf gelöscht",
    "Historique entièrement effacé", "Semua riwayat dihapus", "Đã xóa toàn bộ lịch sử")
add("snack_history_loaded", "Loaded saved calculation", "기록을 불러왔어요", "履歴を呼び出しました",
    "已載入儲存的計算", "Cálculo guardado cargado", "Cálculo salvo carregado", "Gespeicherte Rechnung geladen",
    "Calcul enregistré chargé", "Perhitungan tersimpan dimuat", "Đã tải phép tính đã lưu")
add("history_delete_desc", "Delete entry", "기록 삭제", "履歴を削除", "刪除紀錄", "Eliminar entrada",
    "Excluir entrada", "Eintrag löschen", "Supprimer l'entrée", "Hapus entri", "Xóa mục")

# ── 더보기 ──────────────────────────────────────────────────
add("more_subtitle", "Language, theme, and app info", "언어, 화면 테마, 앱 정보를 설정해요",
    "言語・画面テーマ・アプリ情報を設定します", "設定語言、畫面主題與應用程式資訊", "Idioma, tema y datos de la app",
    "Idioma, tema e informações do app", "Sprache, Design und App-Info", "Langue, thème et infos de l'appli",
    "Bahasa, tema, dan info aplikasi", "Ngôn ngữ, giao diện và thông tin ứng dụng")
add("section_language", "Language", "언어", "言語", "語言", "Idioma", "Idioma", "Sprache", "Langue", "Bahasa", "Ngôn ngữ")
add("language_label", "App language", "앱 언어", "アプリの言語", "應用程式語言", "Idioma de la app",
    "Idioma do app", "App-Sprache", "Langue de l'appli", "Bahasa aplikasi", "Ngôn ngữ ứng dụng")
add("language_system", "System default", "시스템 기본", "システムの既定", "系統預設", "Predeterminado del sistema",
    "Padrão do sistema", "Systemstandard", "Par défaut du système", "Bawaan sistem", "Mặc định hệ thống")
add("dialog_language_title", "Choose language", "언어 선택", "言語を選択", "選擇語言", "Elige idioma",
    "Escolha o idioma", "Sprache wählen", "Choisir la langue", "Pilih bahasa", "Chọn ngôn ngữ")
add("section_theme", "Theme", "화면 테마", "画面テーマ", "畫面主題", "Tema", "Tema", "Design", "Thème", "Tema",
    "Giao diện")
add("theme_system", "System", "시스템 설정", "システム", "跟隨系統", "Sistema", "Sistema", "System", "Système",
    "Sistem", "Hệ thống")
add("theme_light", "Light", "라이트", "ライト", "淺色", "Claro", "Claro", "Hell", "Clair", "Terang", "Sáng")
add("theme_dark", "Dark", "다크", "ダーク", "深色", "Oscuro", "Escuro", "Dunkel", "Sombre", "Gelap", "Tối")
add("section_about", "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
    "Contacto e información", "Contato e informações", "Kontakt & App-Info", "Contact et infos",
    "Kontak & info aplikasi", "Liên hệ & thông tin")
add("row_info", "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
    "Contacto e información de la app", "Contato e informações do app", "Kontakt & App-Info",
    "Contact et infos de l'appli", "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
add("row_info_sub", "Developer psdus · psdus0331@gmail.com", "운영자 psdus · psdus0331@gmail.com",
    "開発者 psdus · psdus0331@gmail.com", "開發者 psdus · psdus0331@gmail.com",
    "Desarrollador psdus · psdus0331@gmail.com", "Desenvolvedor psdus · psdus0331@gmail.com",
    "Entwickler psdus · psdus0331@gmail.com", "Développeur psdus · psdus0331@gmail.com",
    "Pengembang psdus · psdus0331@gmail.com", "Nhà phát triển psdus · psdus0331@gmail.com")
add("row_contact", "Contact page", "문의 페이지", "お問い合わせページ", "聯絡頁面", "Página de contacto",
    "Página de contato", "Kontaktseite", "Page de contact", "Halaman kontak", "Trang liên hệ")
add("row_contact_sub", "Open the contact page", "문의 안내 페이지 열기", "お問い合わせページを開く",
    "開啟聯絡說明頁面", "Abrir la página de contacto", "Abrir a página de contato", "Kontaktseite öffnen",
    "Ouvrir la page de contact", "Buka halaman kontak", "Mở trang liên hệ")
add("row_privacy", "Privacy policy", "개인정보처리방침", "プライバシーポリシー", "隱私權政策",
    "Política de privacidad", "Política de privacidade", "Datenschutzerklärung",
    "Politique de confidentialité", "Kebijakan privasi", "Chính sách quyền riêng tư")
add("row_privacy_sub", "View the privacy policy", "개인정보 처리 방침 보기", "プライバシーポリシーを見る",
    "查看隱私權政策", "Ver la política de privacidad", "Ver a política de privacidade",
    "Datenschutzerklärung ansehen", "Voir la politique de confidentialité", "Lihat kebijakan privasi",
    "Xem chính sách quyền riêng tư")
add("btn_change", "Change", "변경", "変更", "變更", "Cambiar", "Alterar", "Ändern", "Modifier", "Ubah", "Đổi")
add("btn_open", "Open", "열기", "開く", "開啟", "Abrir", "Abrir", "Öffnen", "Ouvrir", "Buka", "Mở")
add("btn_cancel", "Cancel", "취소", "キャンセル", "取消", "Cancelar", "Cancelar", "Abbrechen", "Annuler",
    "Batal", "Hủy")
add("btn_delete", "Delete", "삭제", "削除", "刪除", "Eliminar", "Excluir", "Löschen", "Supprimer", "Hapus", "Xóa")
add("btn_ok", "OK", "확인", "OK", "確定", "Aceptar", "OK", "OK", "OK", "OK", "OK")

# ── 문의하기 · 앱 정보 ───────────────────────────────────────
add("info_subtitle", "Send any issues or ideas to our email.", "불편한 점이나 의견을 이메일로 보내 주세요.",
    "不便な点やご意見はメールでお送りください。", "有任何不便或建議，歡迎寄信告訴我們。",
    "Envíanos tus dudas o sugerencias por correo.", "Envie dúvidas ou sugestões por e-mail.",
    "Schicke Fragen oder Ideen gern per E-Mail.", "Envoyez-nous vos remarques ou idées par e-mail.",
    "Kirim kendala atau saran lewat email.", "Gửi ý kiến hoặc vấn đề qua email cho chúng tôi.")
add("info_section_contact", "Contact", "문의하기", "お問い合わせ", "聯絡我們", "Contacto", "Contato", "Kontakt",
    "Contact", "Kontak", "Liên hệ")
add("info_operator", "Developer", "운영자", "運営者", "開發者", "Desarrollador", "Desenvolvedor", "Entwickler",
    "Développeur", "Pengembang", "Nhà phát triển")
add("info_email", "Email", "이메일", "メール", "電子郵件", "Correo", "E-mail", "E-Mail", "E-mail", "Email", "Email")
add("btn_send_email", "Send email", "메일 보내기", "メールを送る", "寄送郵件", "Enviar correo", "Enviar e-mail",
    "E-Mail senden", "Envoyer un e-mail", "Kirim email", "Gửi email")
add("btn_copy_email", "Copy email", "이메일 복사", "メールをコピー", "複製電子郵件", "Copiar correo",
    "Copiar e-mail", "E-Mail kopieren", "Copier l'e-mail", "Salin email", "Sao chép email")
add("snack_email_copied", "Email address copied", "이메일 주소를 복사했어요", "メールアドレスをコピーしました",
    "已複製電子郵件地址", "Correo electrónico copiado", "Endereço de e-mail copiado", "E-Mail-Adresse kopiert",
    "Adresse e-mail copiée", "Alamat email disalin", "Đã sao chép địa chỉ email")
add("info_section_app", "App info", "앱 정보", "アプリ情報", "應用程式資訊", "Información de la app",
    "Informações do app", "App-Info", "Infos de l'appli", "Info aplikasi", "Thông tin ứng dụng")
add("info_app_version", "App version", "앱 버전", "アプリのバージョン", "應用程式版本", "Versión de la app",
    "Versão do app", "App-Version", "Version de l'appli", "Versi aplikasi", "Phiên bản ứng dụng")
add("info_local_notice", "Calculations and settings are stored only on this device and are never sent to a server.",
    "계산 기록과 설정은 이 기기에만 저장되며 서버로 전송되지 않아요.",
    "計算履歴と設定はこの端末にのみ保存され、サーバーには送信されません。",
    "計算紀錄與設定只儲存在這部裝置上，不會傳送到伺服器。",
    "Los cálculos y ajustes se guardan solo en este dispositivo y nunca se envían a un servidor.",
    "Cálculos e configurações ficam só neste aparelho e nunca são enviados a um servidor.",
    "Rechnungen und Einstellungen werden nur auf diesem Gerät gespeichert und nie an einen Server gesendet.",
    "Les calculs et réglages sont enregistrés uniquement sur cet appareil et jamais envoyés à un serveur.",
    "Perhitungan dan pengaturan hanya disimpan di perangkat ini dan tidak pernah dikirim ke server.",
    "Phép tính và cài đặt chỉ lưu trên thiết bị này, không bao giờ gửi lên máy chủ.")
add("info_ad_notice", "This app shows a Google AdMob banner at the bottom. Internet access and the advertising ID may be used for ads.",
    "이 앱은 하단에 Google AdMob 배너 광고를 표시해요. 광고 게재를 위해 인터넷 연결과 광고 ID가 사용될 수 있어요.",
    "このアプリは画面下部に Google AdMob のバナー広告を表示します。広告配信のためにインターネット接続と広告 ID が使われることがあります。",
    "本應用程式會在底部顯示 Google AdMob 橫幅廣告。刊登廣告時可能會使用網路連線與廣告 ID。",
    "Esta app muestra un banner de Google AdMob abajo. El acceso a internet y el ID de publicidad pueden usarse para los anuncios.",
    "Este app mostra um banner do Google AdMob na parte inferior. Acesso à internet e ID de publicidade podem ser usados nos anúncios.",
    "Diese App zeigt unten ein Google AdMob Banner. Für Anzeigen können Internetzugang und Werbe-ID verwendet werden.",
    "Cette appli affiche une bannière Google AdMob en bas. L'accès Internet et l'identifiant publicitaire peuvent être utilisés pour les annonces.",
    "Aplikasi ini menampilkan banner Google AdMob di bagian bawah. Akses internet dan ID iklan dapat digunakan untuk iklan.",
    "Ứng dụng hiển thị biểu ngữ Google AdMob ở cuối màn hình. Quyền truy cập internet và ID quảng cáo có thể được dùng cho quảng cáo.")
add("toast_cant_open_browser", "Can't open the browser", "브라우저를 열 수 없어요", "ブラウザを開けません",
    "無法開啟瀏覽器", "No se puede abrir el navegador", "Não foi possível abrir o navegador",
    "Browser kann nicht geöffnet werden", "Impossible d'ouvrir le navigateur", "Tidak bisa membuka browser",
    "Không thể mở trình duyệt")
add("toast_no_email_app", "Can't open an email app", "메일 앱을 열 수 없어요", "メールアプリを開けません",
    "無法開啟郵件應用程式", "No se puede abrir una app de correo", "Não foi possível abrir um app de e-mail",
    "E-Mail-App kann nicht geöffnet werden", "Impossible d'ouvrir une appli de messagerie",
    "Tidak bisa membuka aplikasi email", "Không thể mở ứng dụng email")

# ── 인앱 결제: 광고 제거 (remove_ads, 1회성 비소모성 · v1.0.1) ────────────────
add("remove_ads_title",
    "Remove ads", "광고 제거", "広告を削除", "移除廣告", "Quitar anuncios",
    "Remover anúncios", "Werbung entfernen", "Supprimer les publicités", "Hapus iklan", "Xóa quảng cáo")
add("remove_ads_sub",
    "One purchase removes ads permanently for this Google account. If you reinstall the app, use Restore purchase to bring it back.",
    "한 번 결제하면 이 Google 계정에서 광고가 영구히 사라져요. 앱을 다시 설치해도 구매 복원으로 되살릴 수 있어요.",
    "1回の購入で、この Google アカウントの広告が永久に非表示になります。アプリを再インストールしても「購入を復元」で戻せます。",
    "一次購買即可讓這個 Google 帳戶永久不再顯示廣告。重新安裝應用程式後，也可用「還原購買」找回。",
    "Con una sola compra los anuncios desaparecen para siempre en esta cuenta de Google. Si reinstalas la app, usa Restaurar compra para recuperarla.",
    "Uma única compra remove os anúncios para sempre nesta conta Google. Se reinstalar o app, use Restaurar compra para recuperá-la.",
    "Ein einmaliger Kauf entfernt die Werbung für dieses Google-Konto dauerhaft. Bei einer Neuinstallation kannst du sie mit „Kauf wiederherstellen“ zurückholen.",
    "Un seul achat supprime définitivement les publicités pour ce compte Google. Si vous réinstallez l'application, utilisez Restaurer l'achat pour les retrouver.",
    "Satu kali pembelian menghapus iklan secara permanen untuk akun Google ini. Jika Anda menginstal ulang aplikasi, gunakan Pulihkan pembelian untuk mengembalikannya.",
    "Chỉ cần mua một lần là quảng cáo biến mất vĩnh viễn cho tài khoản Google này. Nếu cài lại ứng dụng, hãy dùng Khôi phục giao dịch mua để lấy lại.")
add("remove_ads_button",
    "Remove ads · %1$s", "광고 제거 · %1$s", "広告を削除 · %1$s", "移除廣告 · %1$s", "Quitar anuncios · %1$s",
    "Remover anúncios · %1$s", "Werbung entfernen · %1$s", "Supprimer les publicités · %1$s", "Hapus iklan · %1$s", "Xóa quảng cáo · %1$s")
add("remove_ads_done_badge",
    "Ads removed ✓", "광고 제거 완료 ✓", "広告削除完了 ✓", "廣告已移除 ✓", "Anuncios quitados ✓",
    "Anúncios removidos ✓", "Werbung entfernt ✓", "Publicités supprimées ✓", "Iklan dihapus ✓", "Đã xóa quảng cáo ✓")
add("remove_ads_done_sub",
    "Ads are no longer shown.", "광고가 더 이상 표시되지 않아요.", "広告は表示されなくなりました。", "廣告將不再顯示。",
    "Los anuncios ya no se muestran.", "Os anúncios não são mais exibidos.", "Es werden keine Anzeigen mehr angezeigt.",
    "Les publicités ne s'affichent plus.", "Iklan tidak lagi ditampilkan.", "Quảng cáo không còn hiển thị nữa.")
add("remove_ads_restore",
    "Restore purchase", "구매 복원", "購入を復元", "還原購買", "Restaurar compra",
    "Restaurar compra", "Kauf wiederherstellen", "Restaurer l'achat", "Pulihkan pembelian", "Khôi phục giao dịch mua")
add("remove_ads_play_note",
    "Payment is processed through Google Play.", "결제는 Google Play 스토어를 통해 진행돼요.",
    "お支払いは Google Play で処理されます。", "付款由 Google Play 處理。",
    "El pago se procesa a través de Google Play.", "O pagamento é processado pelo Google Play.",
    "Die Zahlung wird über Google Play abgewickelt.", "Le paiement est traité par Google Play.",
    "Pembayaran diproses melalui Google Play.", "Thanh toán được xử lý qua Google Play.")
add("remove_ads_status_connecting",
    "Connecting to Google Play…", "Google Play 스토어에 연결하는 중…", "Google Play に接続中…", "正在連線至 Google Play…",
    "Conectando con Google Play…", "Conectando ao Google Play…", "Verbindung zu Google Play wird hergestellt…",
    "Connexion à Google Play…", "Menghubungkan ke Google Play…", "Đang kết nối Google Play…")
add("remove_ads_status_connected",
    "Connected to Google Play.", "Google Play 스토어에 연결됐어요.", "Google Play に接続しました。", "已連線至 Google Play。",
    "Conectado a Google Play.", "Conectado ao Google Play.", "Mit Google Play verbunden.",
    "Connecté à Google Play.", "Terhubung ke Google Play.", "Đã kết nối Google Play.")
add("remove_ads_status_unavailable",
    "Google Play is not available right now. Please try again shortly.",
    "Google Play 스토어에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.",
    "現在 Google Play に接続できません。しばらくしてから再度お試しください。",
    "目前無法連線至 Google Play，請稍後再試。",
    "Google Play no está disponible ahora. Inténtalo de nuevo en un momento.",
    "O Google Play não está disponível agora. Tente novamente em instantes.",
    "Google Play ist gerade nicht verfügbar. Bitte versuche es gleich noch einmal.",
    "Google Play n'est pas disponible pour le moment. Réessayez dans un instant.",
    "Google Play tidak tersedia saat ini. Silakan coba lagi sebentar lagi.",
    "Google Play hiện không khả dụng. Vui lòng thử lại sau giây lát.")
add("remove_ads_status_product_unavailable",
    "The remove-ads item could not be loaded. Please try again shortly.",
    "지금은 광고 제거 상품을 불러올 수 없어요. 잠시 후 다시 시도해 주세요.",
    "現在、広告削除の商品を読み込めません。しばらくしてから再度お試しください。",
    "目前無法載入移除廣告商品，請稍後再試。",
    "No se pudo cargar el producto para quitar anuncios. Inténtalo de nuevo en un momento.",
    "Não foi possível carregar o item de remover anúncios. Tente novamente em instantes.",
    "Das Produkt „Werbung entfernen“ konnte nicht geladen werden. Bitte versuche es gleich noch einmal.",
    "Impossible de charger l'article de suppression des publicités. Réessayez dans un instant.",
    "Item hapus iklan tidak dapat dimuat. Silakan coba lagi sebentar lagi.",
    "Không thể tải sản phẩm xóa quảng cáo. Vui lòng thử lại sau giây lát.")
add("remove_ads_status_purchasing",
    "Opening the payment screen…", "결제 화면을 여는 중…", "支払い画面を開いています…", "正在開啟付款畫面…",
    "Abriendo la pantalla de pago…", "Abrindo a tela de pagamento…", "Zahlungsbildschirm wird geöffnet…",
    "Ouverture de l'écran de paiement…", "Membuka layar pembayaran…", "Đang mở màn hình thanh toán…")
add("remove_ads_status_pending",
    "Your payment is pending approval. Ads will disappear once approved.",
    "결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.",
    "支払いを承認中です。承認されると広告が自動的に消えます。",
    "正在等待付款核准，核准後廣告會自動消失。",
    "Tu pago está pendiente de aprobación. Los anuncios desaparecerán cuando se apruebe.",
    "Seu pagamento está aguardando aprovação. Os anúncios desaparecerão quando for aprovado.",
    "Deine Zahlung wartet auf die Freigabe. Nach der Freigabe verschwindet die Werbung automatisch.",
    "Votre paiement est en attente d'approbation. Les publicités disparaîtront dès qu'il sera approuvé.",
    "Pembayaran Anda menunggu persetujuan. Iklan akan hilang setelah disetujui.",
    "Thanh toán của bạn đang chờ duyệt. Quảng cáo sẽ biến mất sau khi được duyệt.")
add("remove_ads_status_purchased",
    "Ads removed.", "광고 제거가 완료됐어요.", "広告の削除が完了しました。", "已移除廣告。",
    "Anuncios quitados.", "Anúncios removidos.", "Werbung entfernt.",
    "Publicités supprimées.", "Iklan dihapus.", "Đã xóa quảng cáo.")
add("remove_ads_status_restored",
    "Purchase restored.", "기존 구매를 복원했어요.", "以前の購入を復元しました。", "已還原先前的購買。",
    "Compra restaurada.", "Compra restaurada.", "Kauf wiederhergestellt.",
    "Achat restauré.", "Pembelian dipulihkan.", "Đã khôi phục giao dịch mua.")
add("remove_ads_status_restore_empty",
    "No purchase to restore was found.", "복원할 구매 내역이 없어요.", "復元できる購入が見つかりません。",
    "找不到可還原的購買紀錄。", "No se encontró ninguna compra para restaurar.",
    "Nenhuma compra encontrada para restaurar.", "Kein Kauf zum Wiederherstellen gefunden.",
    "Aucun achat à restaurer n'a été trouvé.", "Tidak ada pembelian untuk dipulihkan.",
    "Không tìm thấy giao dịch mua nào để khôi phục.")
add("remove_ads_status_canceled",
    "Purchase canceled.", "결제가 취소됐어요.", "購入がキャンセルされました。", "已取消購買。",
    "Compra cancelada.", "Compra cancelada.", "Kauf abgebrochen.",
    "Achat annulé.", "Pembelian dibatalkan.", "Đã hủy giao dịch mua.")
add("remove_ads_status_failed",
    "The purchase could not be completed. Please try again shortly.",
    "결제를 완료하지 못했어요. 잠시 후 다시 시도해 주세요.",
    "購入を完了できませんでした。しばらくしてから再度お試しください。",
    "無法完成購買，請稍後再試。",
    "No se pudo completar la compra. Inténtalo de nuevo en un momento.",
    "Não foi possível concluir a compra. Tente novamente em instantes.",
    "Der Kauf konnte nicht abgeschlossen werden. Bitte versuche es gleich noch einmal.",
    "L'achat n'a pas pu être finalisé. Réessayez dans un instant.",
    "Pembelian tidak dapat diselesaikan. Silakan coba lagi sebentar lagi.",
    "Không thể hoàn tất giao dịch mua. Vui lòng thử lại sau giây lát.")
add("remove_ads_status_already_owned",
    "You already own this item. Loading your purchase…",
    "이미 구매한 상품이에요. 구매 내역을 불러오는 중…",
    "すでに購入済みの商品です。購入履歴を読み込み中…",
    "您已擁有此商品，正在載入購買紀錄…",
    "Ya tienes este producto. Cargando tu compra…",
    "Você já possui este item. Carregando sua compra…",
    "Du besitzt diesen Artikel bereits. Dein Kauf wird geladen…",
    "Vous possédez déjà cet article. Chargement de votre achat…",
    "Anda sudah memiliki item ini. Memuat pembelian Anda…",
    "Bạn đã sở hữu sản phẩm này. Đang tải giao dịch mua của bạn…")

# 번역하지 않는 값 (기본 파일에만, translatable="false")
UNTRANSLATED = [
    ("privacy_policy_url", "https://jootaanim.github.io/percent-calc/privacy-policy.html"),
    ("contact_url", "https://jootaanim.github.io/percent-calc/contact.html"),
    ("admob_banner_unit_id", "ca-app-pub-4656291081553950/7344301104"),
    ("app_version_label", "v1.0.1"),
    ("info_operator_value", "psdus"),
    ("info_email_value", "psdus0331@gmail.com"),
]

BANNED = ["\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle"]


def xml_escape(s):
    s = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    s = s.replace("\\", "\\\\")
    s = s.replace("'", "\\'")
    s = s.replace('"', '\\"')
    return s


def fmt_tokens(s):
    return sorted(re.findall(r"%\d+\$[sd]", s))


def write_strings():
    # 검증
    errors = []
    en_tokens = {k: fmt_tokens(d["en"]) for k, d in S}
    for k, d in S:
        for loc in LOCALES:
            v = d[loc]
            if not v.strip():
                errors.append(f"{k}/{loc}: empty")
            low = v.lower()
            for b in BANNED:
                if b in low:
                    errors.append(f"{k}/{loc}: banned word '{b}' -> {v}")
            if fmt_tokens(v) != en_tokens[k]:
                errors.append(f"{k}/{loc}: format tokens {fmt_tokens(v)} != {en_tokens[k]}")
        if len(d["en"]) > 200:
            errors.append(f"{k}: en too long")
    for k in ("app_name",):
        for loc in LOCALES:
            v = dict(S)[k][loc]
            if len(v) > 30:
                errors.append(f"app_name/{loc} > 30 chars: {len(v)}")
    if errors:
        raise SystemExit("VALIDATION FAILED:\n" + "\n".join(errors))

    for loc in LOCALES:
        folder = os.path.join(RES, DIRS[loc])
        os.makedirs(folder, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
        if loc == "en":
            lines.append("    <!-- 기본(영어) 문자열 — 지원하지 않는 언어는 이 값으로 표시된다. -->")
        for k, d in S:
            lines.append(f'    <string name="{k}">{xml_escape(d[loc])}</string>')
        if loc == "en":
            lines.append("")
            lines.append("    <!-- 번역하지 않는 값 -->")
            for k, v in UNTRANSLATED:
                lines.append(f'    <string name="{k}" translatable="false">{xml_escape(v)}</string>')
        lines.append("</resources>")
        with open(os.path.join(folder, "strings.xml"), "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
    print(f"strings: {len(S)} keys x {len(LOCALES)} locales -> {RES}")


if __name__ == "__main__":
    write_strings()

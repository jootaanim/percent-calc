#!/usr/bin/env python3
"""초간단 퍼센트 계산기 Play Store 등록 문구 10개 언어 생성·검증 (JSON + MD)."""
import json
import os

OUT_DIR = "/workspace/downloads/percent-calc-store-v1.0.0"
PRIVACY = "https://jootaanim.github.io/percent-calc/privacy-policy.html"
CONTACT = "https://jootaanim.github.io/percent-calc/contact.html"
LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}

L = []


def add(locale, language, title, short, full, notes):
    L.append({
        "locale": locale, "language": language,
        "title": title.strip(), "short_description": short.strip(),
        "full_description": full.strip(), "release_notes": notes.strip(),
    })


add("ko-KR", "ko", "초간단 퍼센트 계산기",
    "할인·비율·증감률·역산·본전 수익률을 입력하는 즉시 계산. 복사·기록 저장까지.",
    """숫자만 넣으면 바로 답이 나오는 가장 간단한 퍼센트 계산기입니다.

할인 가격, 비율, 증감률, 부가세 역산, 본전 수익률까지 — 자주 쓰는 퍼센트 계산 6가지를 한 화면에서 칩으로 바로 바꿔 가며 계산해요. 입력하는 즉시 결과가 바뀌고, 결과는 한 번에 복사하거나 기록에 저장해 둘 수 있어요.

■ 6가지 계산 모드
• 할인·세일 — 원가와 할인율을 넣으면 최종 가격과 절약액을 계산. ‘추가 할인’을 켜면 두 번 할인도 계산해요.
• 비율(%) — A가 B의 몇 %인지 계산하고 막대로 보여 줘요.
• 증감률 — A에서 B로 얼마나 올랐거나 내렸는지 상승·하락 배지와 차이 금액으로 알려 줘요.
• X의 Y% — 기준값의 퍼센트 금액과 +A%·-A% 결과를 함께 보여 줘요.
• 역산·원가 — 부가세가 포함된 최종 가격에서 공급가와 부가세를, 할인된 가격에서 원래 가격(정가)과 할인액을 거꾸로 계산해요. 예: 부가세 10% 포함 110,000 → 공급가 100,000 + 부가세 10,000.
• 본전 수익률 — -X% 손실을 회복하려면 몇 % 올라야 하는지 계산해요. 예: 20% 손실 → +25% 필요.

■ 계산이 편한 기능
• 타이핑 즉시 실시간 자동 계산
• 소수점 자릿수 0 / 1 / 2 / 4 선택, 천 단위 콤마 자동 표시
• 빠른 선택 퍼센트 칩(5% · 10% · 15% · 20% · 30% · 50%)
• 결과 원탭 복사와 기록에 저장
• 최대 100건까지 기기에 저장되는 계산 기록 — 눌러서 다시 불러오기, 개별 삭제·전체 삭제
• 계산식도 함께 보여 주어 결과를 믿고 쓸 수 있어요

■ 깔끔한 화면
• 한 화면에 한 가지 계산, 넓은 여백과 둥근 카드의 모던한 디자인
• 라이트 모드와 다크 모드 모두 높은 가독성(시스템 설정 따르기 · 라이트 · 다크 선택)

■ 문의하기 · 앱 정보
• 헤더의 i 버튼으로 어디서나 문의하기 화면을 열 수 있어요.
• 운영자 psdus · 이메일 psdus0331@gmail.com (메일 보내기 · 이메일 복사)
• 문의 페이지: """ + CONTACT + """

■ 개인정보와 저장
• 계산 기록과 설정은 기기 안에만 저장되며 외부 서버로 전송하지 않습니다.
• 회원가입·로그인·계정이 없습니다.
• 계산 기록을 서버에 올리지 않으며, 인터넷은 하단 광고를 불러올 때만 사용합니다.
• 하단에는 Google AdMob 배너 광고가 표시되며, 광고 게재를 위해 인터넷 권한과 광고 ID를 사용합니다.
• 개인정보처리방침: """ + PRIVACY + """

■ 10개 언어 지원
• 한국어, 영어, 일본어, 중국어 번체, 스페인어, 포르투갈어(브라질), 독일어, 프랑스어, 인도네시아어, 베트남어
• 그 외 언어 기기에서는 영어로 표시됩니다.""",
    "v1.0.0 첫 출시 — 6가지 퍼센트 계산 모드, 실시간 계산, 원탭 복사, 기록 저장(최대 100건), 다크 모드, 10개 언어")

add("en-US", "en", "Simple Percentage Calculator",
    "Discount, ratio, change %, reverse tax and break-even — calculated as you type.",
    """The simplest percentage calculator: type a number and the answer appears right away.

Six everyday percentage calculations live on one screen, switched with a single tap. Results update as you type, and you can copy a result in one tap or save it to History.

■ Six calculation modes
• Discount — enter the original price and discount to see the final price and how much you save. Turn on “Extra discount” to apply a second discount.
• Ratio (%) — see what percentage A is of B, with a visual bar.
• Change % — see how much something rose or fell from A to B with an Up/Down badge and the difference.
• X% of Y — get the percentage value plus the result after +A% and -A%.
• Reverse price — work backward from a final price: price before tax and tax amount, or the original price and discount amount. Example: 110,000 with 10% tax → 100,000 + 10,000 tax.
• Break-even — find the gain needed to recover a loss. Example: a 20% loss needs a +25% gain.

■ Built for quick, comfortable use
• Live calculation on every keystroke
• Decimal places 0 / 1 / 2 / 4, automatic thousands separators
• Quick-pick percentage chips (5% · 10% · 15% · 20% · 30% · 50%)
• One-tap copy and save to history
• History of up to 100 calculations stored on your device — tap to reload, delete one or clear all
• The formula is shown alongside each result so you can trust the number

■ Clean design
• One purpose per screen, generous spacing and rounded cards
• High readability in both light and dark mode (System · Light · Dark)

■ Contact & app info
• Tap the i button in the header to open Contact & app info from anywhere.
• Developer psdus · Email psdus0331@gmail.com (send email · copy email)
• Contact page: """ + CONTACT + """

■ Privacy and storage
• Calculations and settings are stored only on your device and never sent to a server.
• No sign-up, no login, no account.
• Internet access is used only to load the banner ad.
• A Google AdMob banner is shown at the bottom; internet permission and the ad ID are used for ads.
• Privacy policy: """ + PRIVACY + """

■ 10 languages
• Korean, English, Japanese, Traditional Chinese, Spanish, Portuguese (Brazil), German, French, Indonesian, Vietnamese
• Other languages fall back to English.""",
    "v1.0.0 — first release: six percentage modes, live results, one-tap copy, history (up to 100), dark mode, 10 languages")

add("ja-JP", "ja", "シンプルパーセント計算機",
    "割引・割合・増減率・税の逆算・元本回復率を入力と同時に計算。コピーと履歴保存も。",
    """数字を入れるだけで答えが出る、いちばんシンプルなパーセント計算機です。

割引価格・割合・増減率・消費税の逆算・元本回復率まで、よく使うパーセント計算6種類をひとつの画面でチップを押して切り替えられます。入力と同時に結果が変わり、結果はワンタップでコピーしたり履歴に保存できます。

■ 6つの計算モード
• 割引・セール — 元の価格と割引率から最終価格と節約額を計算。「追加割引」をオンにすると二重割引も計算できます。
• 割合(%) — AがBの何%かを計算し、バーで表示します。
• 増減率 — AからBへどれだけ上がった・下がったかを上昇・下落バッジと差額で表示します。
• XのY% — 基準値の何%かの金額と、+A%・-A%後の金額を一緒に表示します。
• 逆算・元の価格 — 税込みの最終価格から税抜価格と消費税額を、割引後の価格から元の価格（定価）と割引額を逆算します。例：消費税10%込み 110,000 → 税抜 100,000 + 消費税 10,000。
• 元本回復率 — -X%の損失を取り戻すには何%上がる必要があるかを計算します。例：20%の損失 → +25%必要。

■ 使いやすさへのこだわり
• 入力と同時にリアルタイム計算
• 小数点以下の桁数 0 / 1 / 2 / 4 を選択、3桁区切りカンマを自動表示
• クイック選択チップ（5%・10%・15%・20%・30%・50%）
• 結果のワンタップコピーと履歴への保存
• 端末に最大100件保存できる計算履歴 — タップで呼び出し、個別削除・すべて削除
• 計算式も一緒に表示するので結果を安心して使えます

■ すっきりした画面
• 1画面に1つの計算、ゆったりした余白と丸いカードのモダンなデザイン
• ライトモード・ダークモードともに高い読みやすさ（システム・ライト・ダークを選択）

■ お問い合わせ・アプリ情報
• ヘッダーの i ボタンから、いつでもお問い合わせ画面を開けます。
• 運営者 psdus · メール psdus0331@gmail.com（メールを送る・メールをコピー）
• お問い合わせページ: """ + CONTACT + """

■ プライバシーと保存
• 計算履歴と設定は端末内にのみ保存され、外部サーバーには送信されません。
• 会員登録・ログイン・アカウントなし。
• インターネットは下部の広告を読み込むためだけに使用します。
• 画面下部に Google AdMob のバナー広告を表示し、広告配信のためにインターネット権限と広告 ID を使用します。
• プライバシーポリシー: """ + PRIVACY + """

■ 10言語対応
• 韓国語、英語、日本語、繁体字中国語、スペイン語、ポルトガル語（ブラジル）、ドイツ語、フランス語、インドネシア語、ベトナム語
• その他の言語は英語で表示されます。""",
    "v1.0.0 初回リリース — 6種類のパーセント計算、リアルタイム計算、ワンタップコピー、履歴保存（最大100件）、ダークモード、10言語")

add("zh-TW", "zh", "簡易百分比計算機",
    "折扣、比例、增減率、稅額反推、回本漲幅，邊輸入邊計算。可複製與儲存紀錄。",
    """輸入數字就立刻算出答案，最簡單的百分比計算機。

折扣價格、比例、增減率、稅額反推、回本漲幅——常用的 6 種百分比計算都在同一畫面，點一下就能切換。輸入的同時結果立即更新，結果可一鍵複製或儲存到紀錄。

■ 6 種計算模式
• 折扣・特價 — 輸入原價與折扣率，算出最終價格與省下的金額。開啟「額外折扣」還能計算二次折扣。
• 比例(%) — 算出 A 是 B 的百分之幾，並以長條圖顯示。
• 增減率 — 看出從 A 到 B 上升或下降了多少，附上上升／下降徽章與差額。
• X的Y% — 同時顯示基準值的百分比金額，以及 +A%、-A% 後的結果。
• 反推・原價 — 從含稅的最終價格反推未稅價與稅額，或從折扣後價格反推原價（定價）與折扣金額。例：含 10% 稅 110,000 → 未稅 100,000 + 稅額 10,000。
• 回本收益率 — 計算彌補 -X% 虧損需要上漲多少。例：虧損 20% → 需要 +25%。

■ 順手的功能
• 輸入即時自動計算
• 小數位數可選 0 / 1 / 2 / 4，自動加上千分位逗號
• 快速選擇百分比按鈕（5%・10%・15%・20%・30%・50%）
• 一鍵複製結果與儲存到紀錄
• 最多儲存 100 筆計算紀錄在裝置內 — 點一下重新載入，可單筆刪除或全部刪除
• 同時顯示計算式，讓結果更可信

■ 清爽的畫面
• 一個畫面只做一件事，寬敞留白與圓角卡片的現代設計
• 淺色與深色模式皆清晰易讀（跟隨系統・淺色・深色）

■ 聯絡與應用程式資訊
• 點標題右側的 i 按鈕，隨時可開啟聯絡資訊畫面。
• 開發者 psdus · 電子郵件 psdus0331@gmail.com（寄送郵件・複製電子郵件）
• 聯絡頁面：""" + CONTACT + """

■ 隱私與儲存
• 計算紀錄與設定只儲存在您的裝置內，不會傳送到伺服器。
• 不需註冊、登入或帳號。
• 網路連線僅用於載入底部廣告。
• 底部會顯示 Google AdMob 橫幅廣告，並使用網際網路權限與廣告 ID。
• 隱私權政策：""" + PRIVACY + """

■ 支援 10 種語言
• 韓文、英文、日文、繁體中文、西班牙文、葡萄牙文（巴西）、德文、法文、印尼文、越南文
• 其他語言將以英文顯示。""",
    "v1.0.0 首次推出 — 6 種百分比計算模式、即時計算、一鍵複製、紀錄儲存（最多 100 筆）、深色模式、10 種語言")

add("es-ES", "es", "Calculadora de Porcentajes",
    "Descuento, proporción, variación y precio sin impuesto al instante.",
    """La calculadora de porcentajes más sencilla: escribe un número y la respuesta aparece al momento.

Seis cálculos de porcentaje de uso diario en una sola pantalla, que cambias con un toque. El resultado se actualiza mientras escribes y puedes copiarlo con un toque o guardarlo en el historial.

■ Seis modos de cálculo
• Descuento — introduce el precio original y el descuento para ver el precio final y cuánto ahorras. Activa «Descuento adicional» para aplicar un segundo descuento.
• Proporción (%) — descubre qué porcentaje es A de B, con una barra visual.
• Variación % — mira cuánto subió o bajó de A a B con una insignia de subida/bajada y la diferencia.
• X% de Y — obtén el valor del porcentaje y también el resultado tras +A % y -A %.
• Precio original — calcula hacia atrás desde un precio final: precio sin impuesto y cuota, o precio original y descuento. Ejemplo: 110.000 con 10 % de impuesto → 100.000 + 10.000 de impuesto.
• Recuperación — calcula cuánto hay que subir para recuperar una pérdida. Ejemplo: una pérdida del 20 % necesita un +25 %.

■ Pensada para ir rápido
• Cálculo en tiempo real con cada tecla
• Decimales 0 / 1 / 2 / 4 y separador de miles automático
• Botones rápidos de porcentaje (5 % · 10 % · 15 % · 20 % · 30 % · 50 %)
• Copiar con un toque y guardar en el historial
• Historial de hasta 100 cálculos guardados en el dispositivo: toca para cargar, borra uno o bórralo todo
• La fórmula se muestra junto al resultado para que confíes en la cifra

■ Diseño limpio
• Un propósito por pantalla, mucho espacio y tarjetas redondeadas
• Alta legibilidad en modo claro y oscuro (Sistema · Claro · Oscuro)

■ Contacto e información de la app
• Toca el botón i de la cabecera para abrir Contacto e información desde cualquier lugar.
• Desarrollador psdus · Correo psdus0331@gmail.com (enviar correo · copiar correo)
• Página de contacto: """ + CONTACT + """

■ Privacidad y almacenamiento
• Los cálculos y ajustes se guardan solo en tu dispositivo y nunca se envían a un servidor.
• Sin registro, sin inicio de sesión, sin cuenta.
• La conexión a internet solo se usa para cargar el anuncio inferior.
• Abajo se muestra un banner de Google AdMob; se usan permiso de internet e ID de publicidad.
• Política de privacidad: """ + PRIVACY + """

■ 10 idiomas
• Coreano, inglés, japonés, chino tradicional, español, portugués (Brasil), alemán, francés, indonesio, vietnamita
• Otros idiomas se muestran en inglés.""",
    "v1.0.0 — primera versión: seis modos de porcentaje, cálculo en tiempo real, copiar con un toque, historial (hasta 100), modo oscuro, 10 idiomas")

add("pt-BR", "pt-BR", "Calculadora de Porcentagem",
    "Desconto, proporção, variação, preço sem imposto e recuperação na hora.",
    """A calculadora de porcentagem mais simples: digite um número e a resposta aparece na hora.

Seis cálculos de porcentagem do dia a dia em uma só tela, trocados com um toque. O resultado muda enquanto você digita e pode ser copiado com um toque ou salvo no histórico.

■ Seis modos de cálculo
• Desconto — informe o preço original e o desconto para ver o preço final e quanto você economiza. Ative “Desconto extra” para aplicar um segundo desconto.
• Proporção (%) — descubra qual porcentagem A representa de B, com uma barra visual.
• Variação % — veja quanto subiu ou caiu de A para B com um selo de alta/baixa e a diferença.
• X% de Y — veja o valor da porcentagem e também o resultado após +A% e -A%.
• Preço original — calcule de volta a partir de um preço final: preço sem imposto e imposto, ou preço original e desconto. Exemplo: 110.000 com 10% de imposto → 100.000 + 10.000 de imposto.
• Recuperação — saiba quanto precisa subir para recuperar uma perda. Exemplo: perda de 20% precisa de +25%.

■ Feita para ser rápida
• Cálculo em tempo real a cada tecla
• Casas decimais 0 / 1 / 2 / 4 e separador de milhar automático
• Botões rápidos de porcentagem (5% · 10% · 15% · 20% · 30% · 50%)
• Copiar com um toque e salvar no histórico
• Histórico de até 100 cálculos salvos no aparelho — toque para recarregar, exclua um ou todos
• A fórmula aparece junto ao resultado para você confiar no número

■ Design limpo
• Uma finalidade por tela, bastante espaço e cartões arredondados
• Alta legibilidade nos modos claro e escuro (Sistema · Claro · Escuro)

■ Contato e informações do app
• Toque no botão i do cabeçalho para abrir Contato e informações de qualquer tela.
• Desenvolvedor psdus · E-mail psdus0331@gmail.com (enviar e-mail · copiar e-mail)
• Página de contato: """ + CONTACT + """

■ Privacidade e armazenamento
• Cálculos e configurações ficam só no seu aparelho e nunca são enviados a um servidor.
• Sem cadastro, sem login, sem conta.
• A internet é usada apenas para carregar o anúncio inferior.
• Um banner do Google AdMob aparece na parte inferior; permissão de internet e ID de publicidade são usados.
• Política de privacidade: """ + PRIVACY + """

■ 10 idiomas
• Coreano, inglês, japonês, chinês tradicional, espanhol, português (Brasil), alemão, francês, indonésio, vietnamita
• Outros idiomas aparecem em inglês.""",
    "v1.0.0 — primeira versão: seis modos de porcentagem, cálculo em tempo real, copiar com um toque, histórico (até 100), modo escuro, 10 idiomas")

add("de-DE", "de", "Einfacher Prozentrechner",
    "Rabatt, Anteil, Änderung %, Netto aus Brutto und Break-even — sofort berechnet.",
    """Der einfachste Prozentrechner: Zahl eingeben, Ergebnis erscheint sofort.

Sechs alltägliche Prozentrechnungen auf einem Bildschirm, mit einem Tipp gewechselt. Das Ergebnis ändert sich beim Tippen, und du kannst es mit einem Tipp kopieren oder im Verlauf speichern.

■ Sechs Rechenarten
• Rabatt — Ursprungspreis und Rabatt eingeben, um Endpreis und Ersparnis zu sehen. Mit „Zusätzlicher Rabatt“ rechnest du einen zweiten Rabatt ein.
• Anteil (%) — sieh, wie viel Prozent A von B sind, mit einem Balken.
• Änderung % — sieh, um wie viel etwas von A auf B gestiegen oder gefallen ist, mit Hoch/Tief-Abzeichen und Differenz.
• X % von Y — Prozentwert sowie das Ergebnis nach +A % und -A %.
• Rückrechnung — vom Endpreis zurückrechnen: Preis ohne Steuer und Steuerbetrag oder Originalpreis und Rabattbetrag. Beispiel: 110.000 inkl. 10 % Steuer → 100.000 + 10.000 Steuer.
• Break-even — sieh, wie viel Plus nötig ist, um einen Verlust auszugleichen. Beispiel: 20 % Verlust braucht +25 %.

■ Schnell und bequem
• Echtzeitberechnung bei jeder Eingabe
• Dezimalstellen 0 / 1 / 2 / 4, automatische Tausenderpunkte
• Schnellauswahl-Chips (5 % · 10 % · 15 % · 20 % · 30 % · 50 %)
• Mit einem Tipp kopieren und im Verlauf speichern
• Verlauf mit bis zu 100 Rechnungen auf dem Gerät – antippen zum Laden, einzeln oder alle löschen
• Die Formel steht neben dem Ergebnis, damit du der Zahl vertrauen kannst

■ Klar gestaltet
• Eine Aufgabe pro Bildschirm, viel Weißraum und runde Karten
• Gut lesbar im hellen und dunklen Design (System · Hell · Dunkel)

■ Kontakt & App-Info
• Tippe oben auf i, um Kontakt & App-Info von überall zu öffnen.
• Entwickler psdus · E-Mail psdus0331@gmail.com (E-Mail senden · E-Mail kopieren)
• Kontaktseite: """ + CONTACT + """

■ Datenschutz und Speicherung
• Rechnungen und Einstellungen bleiben nur auf dem Gerät und werden nie an einen Server gesendet.
• Keine Anmeldung, kein Konto.
• Internet wird nur zum Laden des Banners verwendet.
• Unten wird ein Google AdMob Banner gezeigt; dafür werden Internetberechtigung und Werbe-ID verwendet.
• Datenschutzerklärung: """ + PRIVACY + """

■ 10 Sprachen
• Koreanisch, Englisch, Japanisch, traditionelles Chinesisch, Spanisch, Portugiesisch (Brasilien), Deutsch, Französisch, Indonesisch, Vietnamesisch
• Andere Sprachen erscheinen auf Englisch.""",
    "v1.0.0 — erste Version: sechs Prozent-Modi, Echtzeitberechnung, Ein-Tipp-Kopieren, Verlauf (bis 100), Dark Mode, 10 Sprachen")

add("fr-FR", "fr", "Calculateur de Pourcentage",
    "Remise, proportion, variation et prix hors taxe — calculés pendant la saisie.",
    """Le calculateur de pourcentage le plus simple : saisissez un nombre, le résultat s'affiche aussitôt.

Six calculs de pourcentage du quotidien sur un seul écran, changés d'un geste. Le résultat se met à jour pendant la saisie, et vous pouvez le copier ou l'enregistrer dans l'historique d'un geste.

■ Six modes de calcul
• Remise — saisissez le prix d'origine et la remise pour voir le prix final et l'économie. Activez « Remise supplémentaire » pour appliquer une seconde remise.
• Proportion (%) — découvrez quel pourcentage A représente de B, avec une barre visuelle.
• Variation % — voyez de combien cela a monté ou baissé de A à B, avec un badge hausse/baisse et la différence.
• X % de Y — obtenez la valeur du pourcentage ainsi que le résultat après +A % et -A %.
• Prix d'origine — remontez depuis un prix final : prix hors taxe et montant de la taxe, ou prix d'origine et remise. Exemple : 110 000 avec 10 % de taxe → 100 000 + 10 000 de taxe.
• Retour à l'équilibre — voyez quelle hausse est nécessaire pour récupérer une perte. Exemple : une perte de 20 % demande +25 %.

■ Pensé pour la rapidité
• Calcul en temps réel à chaque touche
• Décimales 0 / 1 / 2 / 4 et séparateur de milliers automatique
• Boutons rapides de pourcentage (5 % · 10 % · 15 % · 20 % · 30 % · 50 %)
• Copier d'un geste et enregistrer dans l'historique
• Historique de 100 calculs au maximum enregistrés sur l'appareil : touchez pour recharger, supprimez un ou tout
• La formule s'affiche à côté du résultat pour que vous puissiez lui faire confiance

■ Un design épuré
• Un objectif par écran, des espaces généreux et des cartes arrondies
• Très lisible en mode clair et sombre (Système · Clair · Sombre)

■ Contact et infos de l'appli
• Touchez le bouton i en haut pour ouvrir Contact et infos depuis n'importe quel écran.
• Développeur psdus · E-mail psdus0331@gmail.com (envoyer un e-mail · copier l'e-mail)
• Page de contact : """ + CONTACT + """

■ Confidentialité et stockage
• Les calculs et réglages sont enregistrés uniquement sur cet appareil et jamais envoyés à un serveur.
• Ni inscription, ni connexion, ni compte.
• Internet sert uniquement à charger la bannière du bas.
• Une bannière Google AdMob s'affiche en bas ; l'autorisation Internet et l'identifiant publicitaire sont utilisés.
• Politique de confidentialité : """ + PRIVACY + """

■ 10 langues
• Coréen, anglais, japonais, chinois traditionnel, espagnol, portugais (Brésil), allemand, français, indonésien, vietnamien
• Les autres langues s'affichent en anglais.""",
    "v1.0.0 — première version : six modes de pourcentage, calcul en temps réel, copie en un geste, historique (jusqu'à 100), mode sombre, 10 langues")

add("id", "id", "Kalkulator Persen Sederhana",
    "Diskon, rasio, perubahan %, harga sebelum pajak, dan impas — langsung.",
    """Kalkulator persen paling sederhana: masukkan angka dan hasilnya langsung muncul.

Enam perhitungan persen sehari-hari ada dalam satu layar dan bisa diganti dengan sekali ketuk. Hasil berubah saat Anda mengetik, lalu bisa disalin sekali ketuk atau disimpan ke riwayat.

■ Enam mode perhitungan
• Diskon — masukkan harga awal dan diskon untuk melihat harga akhir dan penghematan. Aktifkan “Diskon tambahan” untuk diskon kedua.
• Rasio (%) — cari tahu berapa persen A dari B, lengkap dengan bilah visual.
• Perubahan % — lihat berapa naik atau turunnya dari A ke B dengan lencana naik/turun dan selisihnya.
• X% dari Y — dapatkan nilai persentasenya sekaligus hasil setelah +A% dan -A%.
• Hitung balik — hitung mundur dari harga akhir: harga sebelum pajak dan pajaknya, atau harga awal dan diskonnya. Contoh: 110.000 termasuk pajak 10% → 100.000 + pajak 10.000.
• Impas — cari tahu berapa persen kenaikan untuk menutup kerugian. Contoh: rugi 20% perlu +25%.

■ Cepat dan nyaman
• Perhitungan langsung saat mengetik
• Jumlah desimal 0 / 1 / 2 / 4 dan pemisah ribuan otomatis
• Tombol pilihan cepat (5% · 10% · 15% · 20% · 30% · 50%)
• Salin hasil sekali ketuk dan simpan ke riwayat
• Riwayat hingga 100 perhitungan tersimpan di perangkat — ketuk untuk memuat lagi, hapus satu atau semua
• Rumus ditampilkan bersama hasil agar Anda yakin pada angkanya

■ Tampilan rapi
• Satu tujuan per layar, ruang lega, dan kartu membulat
• Nyaman dibaca di mode terang dan gelap (Sistem · Terang · Gelap)

■ Kontak & info aplikasi
• Ketuk tombol i di kepala layar untuk membuka Kontak & info aplikasi dari mana saja.
• Pengembang psdus · Email psdus0331@gmail.com (kirim email · salin email)
• Halaman kontak: """ + CONTACT + """

■ Privasi dan penyimpanan
• Perhitungan dan pengaturan hanya tersimpan di perangkat Anda dan tidak pernah dikirim ke server.
• Tanpa pendaftaran, tanpa login, tanpa akun.
• Internet hanya dipakai untuk memuat iklan di bagian bawah.
• Banner Google AdMob tampil di bagian bawah; izin internet dan ID iklan digunakan untuk iklan.
• Kebijakan privasi: """ + PRIVACY + """

■ 10 bahasa
• Korea, Inggris, Jepang, Mandarin Tradisional, Spanyol, Portugis (Brasil), Jerman, Prancis, Indonesia, Vietnam
• Bahasa lain tampil dalam bahasa Inggris.""",
    "v1.0.0 — rilis pertama: enam mode persen, hitung langsung, salin sekali ketuk, riwayat (hingga 100), mode gelap, 10 bahasa")

add("vi-VN", "vi", "Máy tính Phần trăm Đơn giản",
    "Giảm giá, tỷ lệ, thay đổi %, giá trước thuế và hòa vốn — tính ngay khi nhập.",
    """Máy tính phần trăm đơn giản nhất: nhập số là kết quả hiện ra ngay.

Sáu phép tính phần trăm hằng ngày nằm chung một màn hình, đổi chỉ bằng một chạm. Kết quả thay đổi khi bạn nhập và có thể sao chép hay lưu vào lịch sử chỉ với một chạm.

■ Sáu chế độ tính
• Giảm giá — nhập giá ban đầu và mức giảm để xem giá cuối cùng và số tiền tiết kiệm. Bật “Giảm giá thêm” để áp dụng mức giảm thứ hai.
• Tỷ lệ (%) — xem A bằng bao nhiêu phần trăm của B, kèm thanh trực quan.
• Thay đổi % — xem từ A đến B tăng hay giảm bao nhiêu với nhãn tăng/giảm và chênh lệch.
• X% của Y — xem giá trị phần trăm cùng kết quả sau khi +A% và -A%.
• Tính ngược — tính ngược từ giá cuối cùng: giá trước thuế và tiền thuế, hoặc giá gốc và tiền giảm giá. Ví dụ: 110.000 đã gồm 10% thuế → 100.000 + thuế 10.000.
• Hòa vốn — xem cần tăng bao nhiêu phần trăm để gỡ khoản lỗ. Ví dụ: lỗ 20% cần +25%.

■ Nhanh và tiện
• Tính ngay khi nhập từng phím
• Số chữ số thập phân 0 / 1 / 2 / 4, tự động dấu phân cách hàng nghìn
• Nút chọn nhanh phần trăm (5% · 10% · 15% · 20% · 30% · 50%)
• Sao chép kết quả và lưu vào lịch sử bằng một chạm
• Lịch sử lưu tối đa 100 phép tính trên máy — chạm để tải lại, xóa một hoặc tất cả
• Công thức được hiển thị cùng kết quả để bạn yên tâm về con số

■ Giao diện gọn gàng
• Mỗi màn hình một mục đích, khoảng trắng rộng và thẻ bo góc
• Dễ đọc ở cả chế độ sáng và tối (Hệ thống · Sáng · Tối)

■ Liên hệ & thông tin ứng dụng
• Chạm nút i trên đầu màn hình để mở Liên hệ & thông tin ứng dụng từ bất cứ đâu.
• Nhà phát triển psdus · Email psdus0331@gmail.com (gửi email · sao chép email)
• Trang liên hệ: """ + CONTACT + """

■ Quyền riêng tư và lưu trữ
• Phép tính và cài đặt chỉ lưu trên máy của bạn và không bao giờ gửi lên máy chủ.
• Không đăng ký, không đăng nhập, không tài khoản.
• Internet chỉ dùng để tải quảng cáo ở cuối màn hình.
• Google AdMob hiển thị biểu ngữ quảng cáo ở cuối; ứng dụng dùng quyền internet và ID quảng cáo.
• Chính sách quyền riêng tư: """ + PRIVACY + """

■ 10 ngôn ngữ
• Hàn, Anh, Nhật, Trung phồn thể, Tây Ban Nha, Bồ Đào Nha (Brazil), Đức, Pháp, Indonesia, Việt
• Ngôn ngữ khác sẽ hiển thị bằng tiếng Anh.""",
    "v1.0.0 — bản phát hành đầu tiên: sáu chế độ phần trăm, tính ngay khi nhập, sao chép một chạm, lịch sử (tối đa 100), giao diện tối, 10 ngôn ngữ")


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    errors = []
    for x in L:
        for k, lim in LIMITS.items():
            if len(x[k]) > lim:
                errors.append(f"{x['locale']} {k} too long: {len(x[k])} > {lim}")
            if len(x[k]) == 0:
                errors.append(f"{x['locale']} {k} empty")
        for k in ("title", "short_description", "full_description", "release_notes"):
            low = x[k].lower()
            for b in ("\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle"):
                if b in low:
                    errors.append(f"{x['locale']} {k} has banned word '{b}'")
    if errors:
        raise SystemExit("VALIDATION FAILED:\n" + "\n".join(errors))

    doc = {
        "app": "초간단 퍼센트 계산기 (Simple Percentage Calculator)",
        "package": "com.jootaanim.percentcalc",
        "version_name": "1.0.0",
        "version_code": 1,
        "generated_on": "2026-12-29",
        "primary_language": "ko-KR",
        "privacy_policy_url": PRIVACY,
        "contact_page_url": CONTACT,
        "contact_email": "psdus0331@gmail.com",
        "limits": LIMITS,
        "supported_locales": [x["locale"] for x in L],
        "listings": L,
    }
    with open(os.path.join(OUT_DIR, "playstore_listings_10lang.json"), "w", encoding="utf-8") as f:
        json.dump(doc, f, ensure_ascii=False, indent=2)

    md = ["# 초간단 퍼센트 계산기 v1.0.0 — Play Store 등록 문구 (10개 언어)", ""]
    md.append("- 패키지명: `com.jootaanim.percentcalc` · 버전 `1.0.0` (versionCode 1)")
    md.append(f"- 개인정보처리방침: {PRIVACY}")
    md.append(f"- 문의 페이지: {CONTACT}")
    md.append("- 문의: psdus0331@gmail.com")
    md.append("")
    for x in L:
        md.append(f"## {x['locale']} ({x['language']})")
        md.append("")
        md.append(f"**제목** ({len(x['title'])}/30): {x['title']}")
        md.append("")
        md.append(f"**간단 설명** ({len(x['short_description'])}/80): {x['short_description']}")
        md.append("")
        md.append(f"**출시 노트** ({len(x['release_notes'])}/500): {x['release_notes']}")
        md.append("")
        md.append(f"**전체 설명** ({len(x['full_description'])}/4000):")
        md.append("")
        md.append("```")
        md.append(x["full_description"])
        md.append("```")
        md.append("")
    with open(os.path.join(OUT_DIR, "playstore_listings_10lang.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    for x in L:
        print(x["locale"], "title", len(x["title"]), "short", len(x["short_description"]),
              "full", len(x["full_description"]), "notes", len(x["release_notes"]))
    print("OK ->", OUT_DIR)


if __name__ == "__main__":
    main()

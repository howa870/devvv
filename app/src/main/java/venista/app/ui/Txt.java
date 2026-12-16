package venista.app.ui;

import android.content.Context;
import android.content.res.Resources;
import android.util.SparseArray;

import java.util.Locale;

import venista.app.R;

/**
 * The words of the added features, written here instead of looked up as resources: inside Instagram
 * the lookup can answer with another string of its own. Generated from strings.xml.
 */
public final class Txt {
    private static final SparseArray<String[]> WORDS = new SparseArray<>();
    private static Context app;

    static {
        t(R.string.ifl_a0_01, "Backup Options",
                "خيارات النسخة الاحتياطية");
        t(R.string.ifl_a0_02, "Update Settings",
                "تحديث الإعدادات");
        t(R.string.ifl_a0_03, "Language",
                "اللغة");
        t(R.string.ifl_a0_04, "Library",
                "المكتبة");
        t(R.string.ifl_a0_08, "Miscellaneous",
                "أخرى");
        t(R.string.ifl_a1_01, "About Venista",
                "عن {Venista}");
        t(R.string.ifl_autoplay_on, "Video autoplay: OFF (tap a video to play it; restart Instagram)",
                "التشغيل التلقائي للفيديو: متوقف (اضغط على الفيديو لتشغيله، وأعد تشغيل إنستغرام)");
        t(R.string.ifl_call_save_failed, "Could not save the call recording: %1$s",
                "تعذّر حفظ تسجيل المكالمة: %1$s");
        t(R.string.ifl_call_saved, "Call recording saved to %1$s",
                "تم حفظ تسجيل المكالمة في %1$s");
        t(R.string.ifl_call_started, "Venista is recording this call. Let the other person know.",
                "إنستافيل يسجّل هذه المكالمة. أخبر الطرف الآخر بذلك.");
        t(R.string.ifl_call_tile_on, "Call recording: ON (both sides)",
                "تسجيل المكالمات: مفعّل (الطرفان)");
        t(R.string.ifl_chatbg_pick, "Choose a picture",
                "اختيار صورة");
        t(R.string.ifl_chatbg_remove, "Remove background",
                "إزالة الخلفية");
        t(R.string.ifl_chatbg_title, "Chat background",
                "خلفية المحادثة");
        t(R.string.ifl_comment_copied, "Comment copied",
                "تم نسخ التعليق");
        t(R.string.ifl_comment_copy, "Copy / select text",
                "نسخ وتحديد النص");
        t(R.string.ifl_comment_failed, "Could not save the image",
                "تعذّر حفظ الصورة");
        t(R.string.ifl_comment_image, "Save as image",
                "تصدير كصورة");
        t(R.string.ifl_comment_no_text, "No text found in this comment",
                "لم أجد نصاً في هذا التعليق");
        t(R.string.ifl_comment_saved, "Saved to the gallery",
                "تم الحفظ في المعرض");
        t(R.string.ifl_comment_scroll, "Scroll until the whole comment is visible",
                "مرّر حتى يظهر التعليق كاملاً");
        t(R.string.ifl_diag_copied, "Copied",
                "تم النسخ");
        t(R.string.ifl_diag_copy, "Copy",
                "نسخ");
        t(R.string.ifl_diag_refresh, "Refresh",
                "تحديث");
        t(R.string.ifl_diag_tile, "Diagnostics: check that features really run",
                "التشخيص: تأكد أن الميزات تعمل فعلاً");
        t(R.string.ifl_diag_title, "Diagnostics",
                "التشخيص");
        t(R.string.ifl_dmh_after, "After",
                "بعد");
        t(R.string.ifl_dmh_all, "All",
                "الكل");
        t(R.string.ifl_dmh_before, "Before",
                "قبل");
        t(R.string.ifl_dmh_clear, "Clear",
                "مسح");
        t(R.string.ifl_dmh_cleared, "History cleared.",
                "تم مسح السجل.");
        t(R.string.ifl_dmh_deleted, "Deleted",
                "المحذوفة");
        t(R.string.ifl_dmh_edited, "Edited",
                "المعدّلة");
        t(R.string.ifl_dmh_empty, "Nothing yet. Messages are noticed while Instagram is running; open your chats once so they are stored.",
                "لا شيء بعد. تُلاحظ الرسائل أثناء تشغيل إنستغرام، فافتح محادثاتك مرة لتُخزَّن.");
        t(R.string.ifl_dmh_sent, "Sent",
                "أُرسلت");
        t(R.string.ifl_dmh_tag_deleted, "DELETED",
                "محذوفة");
        t(R.string.ifl_dmh_tag_edited, "EDITED",
                "معدّلة");
        t(R.string.ifl_dmh_tile, "Deleted and edited messages",
                "الرسائل المحذوفة والمعدّلة");
        t(R.string.ifl_dmh_title, "Deleted and edited messages",
                "الرسائل المحذوفة والمعدّلة");
        t(R.string.ifl_dmsave_on, "Keep deleted and edited messages: ON (saved on this phone only)",
                "حفظ الرسائل المحذوفة والمعدّلة: مفعّل (تُحفظ على هذا الجوال فقط)");
        t(R.string.ifl_dmscan_done, "Done. Open Diagnostics and copy the report.",
                "تم. افتح التشخيص وانسخ التقرير.");
        t(R.string.ifl_dmscan_running, "Scanning… no message text is read.",
                "جارٍ الفحص… لا يُقرأ أي نص رسالة.");
        t(R.string.ifl_dmscan_tile, "Scan message storage (shape only, for deleted/edited messages)",
                "فحص مخزن الرسائل (الهيكل فقط، لميزة المحذوف والمعدّل)");
        t(R.string.ifl_dmt_edits_title, "Edit history",
                "سجل التعديلات");
        t(R.string.ifl_dmt_no_edits, "No earlier versions were recorded.",
                "لم تُسجَّل نسخ سابقة.");
        t(R.string.ifl_dmt_tap_edits, "Tap to see the earlier versions",
                "اضغط لعرض النسخ السابقة");
        t(R.string.ifl_dmt_title, "Saved chat",
                "المحادثة المحفوظة");
        t(R.string.ifl_emoji_tile, "App emoji: tap to choose an emoji font file",
                "إيموجي التطبيق: اضغط لاختيار ملف خط إيموجي");
        t(R.string.ifl_employee_on, "Employee mode: ON (restart Instagram to apply)",
                "وضع الموظف: مفعّل (أعد تشغيل إنستغرام للتطبيق)");
        t(R.string.ifl_font_applied, "Applied. It shows on every screen as it is drawn.",
                "تم التطبيق. يظهر في كل شاشة أثناء رسمها.");
        t(R.string.ifl_font_error, "Could not read the file.",
                "تعذّرت قراءة الملف.");
        t(R.string.ifl_font_needs_text, "This emoji font also contains letters and digits. Choose an app font first, then add the emoji font.",
                "خط الإيموجي هذا يحتوي أيضاً على أحرف وأرقام. اختر خط التطبيق أولاً ثم أضف خط الإيموجي.");
        t(R.string.ifl_font_not_a_font, "This file is not a usable font. Use a .ttf or .otf file.",
                "هذا الملف ليس خطاً صالحاً. استخدم ملف ‎.ttf‎ أو ‎.otf‎.");
        t(R.string.ifl_font_reset, "Reset font and emoji to Instagram defaults",
                "إعادة الخط والإيموجي إلى الافتراضي");
        t(R.string.ifl_font_tile, "App font: tap to choose a font file",
                "خط التطبيق: اضغط لاختيار ملف خط");
        t(R.string.ifl_font_too_big, "This font file is too large (limit 40 MB).",
                "ملف الخط كبير جداً (الحد 40 ميغابايت).");
        t(R.string.ifl_font_was_reset, "Font and emoji reset.",
                "تمت إعادة الخط والإيموجي.");
        t(R.string.ifl_ghost_tile_on, "Ghost mode: ON (story views hidden)",
                "وضع الشبح: مفعّل (مشاهدة القصص مخفية)");
        t(R.string.ifl_grab_chat, "Save chat media",
                "تحميل وسائط المحادثة");
        t(R.string.ifl_grab_open_first, "Open it first, then tap download",
                "افتحها أولاً ثم اضغط تحميل");
        t(R.string.ifl_home_button, "Venista settings",
                "إعدادات Venista");
        t(R.string.ifl_media_all, "All",
                "الكل");
        t(R.string.ifl_media_audio, "Audio",
                "صوت");
        t(R.string.ifl_media_count, "%1$d items, newest first",
                "%1$d عنصر، الأحدث أولًا");
        t(R.string.ifl_media_downloading, "Downloading…",
                "جارٍ التحميل…");
        t(R.string.ifl_media_empty, "Nothing captured yet. Open some media in Instagram, then refresh.",
                "لم يُلتقط شيء بعد. افتح وسائط داخل إنستغرام ثم اضغط تحديث.");
        t(R.string.ifl_media_hint, "Browse in Instagram first (reels, photos, chats, profiles), then come back and tap an item to download it.",
                "تصفّح داخل إنستغرام أولاً (ريلز، صور، محادثات، بروفايلات) ثم ارجع واضغط على أي عنصر لتحميله.");
        t(R.string.ifl_media_image, "Photo",
                "صورة");
        t(R.string.ifl_media_refresh, "Refresh",
                "تحديث");
        t(R.string.ifl_media_save_failed, "Could not save: %1$s",
                "تعذّر الحفظ: %1$s");
        t(R.string.ifl_media_saved, "Saved to %1$s",
                "تم الحفظ في %1$s");
        t(R.string.ifl_media_tile, "Media saver (reels, stories, photos, voice)",
                "حافظ الميديا (ريلز، قصص، صور، بصمات)");
        t(R.string.ifl_media_title, "Media saver",
                "حافظ الميديا");
        t(R.string.ifl_media_video, "Video",
                "فيديو");
        t(R.string.ifl_menu_save, "Save / download",
                "حفظ / تحميل");
        t(R.string.ifl_mic_record, "Record a voice message",
                "تسجيل بصمة عادية");
        t(R.string.ifl_notes_on, "Notes tray: HIDDEN (restart Instagram to apply)",
                "شريط الملاحظات: مخفي (أعد تشغيل إنستغرام للتطبيق)");
        t(R.string.ifl_pick_video, "Choose this video",
                "اختر الفيديو المطلوب");
        t(R.string.ifl_png_black, "Black text",
                "نص أسود");
        t(R.string.ifl_png_bubble, "Inside a bubble",
                "داخل فقاعة");
        t(R.string.ifl_png_original, "Original photo",
                "الصورة الأصلية");
        t(R.string.ifl_png_rounded, "PNG with see-through corners",
                "PNG بزوايا شفافة");
        t(R.string.ifl_png_title, "Save as PNG",
                "حفظ كصورة PNG");
        t(R.string.ifl_png_white, "White text",
                "نص أبيض");
        t(R.string.ifl_post_caption, "Copy or translate caption",
                "نسخ أو ترجمة الوصف");
        t(R.string.ifl_post_save, "Download post",
                "تحميل المنشور");
        t(R.string.ifl_postbtn_on, "Download buttons on posts: ON (tap to turn off)",
                "أزرار التنزيل على المنشورات: مفعّلة (اضغط للإيقاف)");
        t(R.string.ifl_profile_save, "Save picture",
                "تحميل الصورة");
        t(R.string.ifl_rec_clear, "Clear and start over",
                "مسح والبدء من جديد");
        t(R.string.ifl_rec_problem, "Describe a problem here",
                "اكتب المشكلة التي هنا");
        t(R.string.ifl_rec_share, "Share the report",
                "مشاركة التقرير");
        t(R.string.ifl_rec_stop, "Stop the recorder",
                "إيقاف المسجل");
        t(R.string.ifl_rec_title, "Activity recorder",
                "مسجل النشاط");
        t(R.string.ifl_section_look, "APPEARANCE",
                "المظهر");
        t(R.string.ifl_section_media, "DOWNLOADS & MEDIA",
                "الوسائط والمكالمات");
        t(R.string.ifl_section_privacy, "PRIVACY",
                "الخصوصية");
        t(R.string.ifl_section_tools, "TOOLS",
                "الأدوات");
        t(R.string.ifl_seen_on, "Hide \"Seen\" in chats: ON (tap to turn off)",
                "إخفاء \"تمت المشاهدة\" في المحادثات: مفعّل (اضغط للإيقاف)");
        t(R.string.ifl_shield_on, "Screenshot shield: ON (no alerts are sent)",
                "درع لقطة الشاشة: مفعّل (لا تُرسل تنبيهات)");
        t(R.string.ifl_story_downloading, "Downloading…",
                "جارٍ التنزيل…");
        t(R.string.ifl_story_failed, "Could not save",
                "تعذّر الحفظ");
        t(R.string.ifl_story_link, "Download link",
                "رابط التحميل");
        t(R.string.ifl_story_none, "No story link captured yet, let it play first",
                "لم يُلتقط رابط بعد، انتظر حتى يشتغل الستوري");
        t(R.string.ifl_story_save, "Save story",
                "حفظ الستوري");
        t(R.string.ifl_taps_on, "Trace taps: ON (records the id names of touched views; restart Instagram)",
                "تتبع اللمسات: مفعّل (يسجل أسماء العناصر التي تلمسها، أعد تشغيل إنستغرام)");
        t(R.string.ifl_text_copied, "Copied",
                "تم النسخ");
        t(R.string.ifl_text_copy, "Copy all",
                "نسخ الكل");
        t(R.string.ifl_text_none, "No text found here",
                "لم أجد نصاً هنا");
        t(R.string.ifl_text_translate, "Translate to %1$s",
                "ترجمة إلى %1$s");
        t(R.string.ifl_text_translate_failed, "Translation failed, check the connection",
                "فشلت الترجمة، تأكد من الإنترنت");
        t(R.string.ifl_text_translating, "Translating…",
                "جارٍ الترجمة…");
        t(R.string.ifl_trace_failed, "Could not save the trace log.",
                "تعذر حفظ سجل التتبع.");
        t(R.string.ifl_trace_on, "Trace log: ON (screens and network paths, no content)",
                "سجل التتبع: مفعّل (الشاشات ومسارات الشبكة بدون محتوى)");
        t(R.string.ifl_trace_save, "Save trace log to Downloads",
                "حفظ سجل التتبع في التنزيلات");
        t(R.string.ifl_trace_saved, "Saved: %1$s",
                "تم الحفظ: %1$s");
        t(R.string.ifl_translate_to, "Translate to",
                "لغة الترجمة");
        t(R.string.ifl_typing_on, "Hide typing indicator: ON (tap to turn off)",
                "إخفاء مؤشر الكتابة: مفعّل (اضغط للإيقاف)");
        t(R.string.ifl_ui_admin, "Admin dashboard",
                "لوحة المشرف");
        t(R.string.ifl_ui_autoplay, "Stop video autoplay",
                "إيقاف التشغيل التلقائي");
        t(R.string.ifl_ui_call, "Call recording",
                "تسجيل المكالمات");
        t(R.string.ifl_ui_call_d, "Both sides. Tell the other person",
                "الطرفان. أخبر الطرف الآخر");
        t(R.string.ifl_ui_chat, "Community chat",
                "مجموعة المجتمع");
        t(R.string.ifl_ui_crashes, "Crash reports",
                "تقارير الأعطال");
        t(R.string.ifl_ui_credit, "Venista by mamiiblt",
                "Venista من تطوير mamiiblt");
        t(R.string.ifl_ui_dmsave, "Keep deleted messages",
                "الاحتفاظ بالرسائل المحذوفة");
        t(R.string.ifl_ui_dmsave_d, "Deleted and edited, stored on this phone only",
                "المحذوفة والمعدلة، تُحفظ على هذا الهاتف فقط");
        t(R.string.ifl_ui_dmscan, "Scan message storage",
                "فحص تخزين الرسائل");
        t(R.string.ifl_ui_emoji, "App emoji",
                "إيموجي التطبيق");
        t(R.string.ifl_ui_emoji_set, "App emoji (custom)",
                "إيموجي التطبيق (مخصص)");
        t(R.string.ifl_ui_employee, "Employee mode",
                "وضع الموظف");
        t(R.string.ifl_ui_font, "App font",
                "خط التطبيق");
        t(R.string.ifl_ui_font_d, "Choose a .ttf or .otf file",
                "اختر ملف ‎.ttf أو ‎.otf");
        t(R.string.ifl_ui_font_set, "App font (custom)",
                "خط التطبيق (مخصص)");
        t(R.string.ifl_ui_general, "GENERAL",
                "عام");
        t(R.string.ifl_ui_ghost, "Ghost mode",
                "وضع الشبح");
        t(R.string.ifl_ui_ghost_d, "View stories without being listed",
                "شاهد القصص دون أن يظهر اسمك");
        t(R.string.ifl_ui_guide, "Guide",
                "الدليل");
        t(R.string.ifl_ui_media_d, "Reels, stories, photos and voice",
                "الريلز والقصص والصور والبصمات");
        t(R.string.ifl_ui_no_results, "Nothing matches",
                "لا توجد نتائج");
        t(R.string.ifl_ui_notes, "Hide notes tray",
                "إخفاء الملاحظات");
        t(R.string.ifl_ui_postbtn, "Download buttons",
                "أزرار التحميل");
        t(R.string.ifl_ui_postbtn_d, "On posts and reels",
                "على المنشورات والريلز");
        t(R.string.ifl_ui_restart_d, "Restart Instagram to apply",
                "أعد تشغيل إنستغرام للتطبيق");
        t(R.string.ifl_ui_search, "Search settings…",
                "ابحث في الإعدادات…");
        t(R.string.ifl_ui_seen, "Hide Seen",
                "إخفاء تمت المشاهدة");
        t(R.string.ifl_ui_seen_d, "Opening a chat does not mark it as seen",
                "فتح المحادثة لا يظهر كمشاهدة");
        t(R.string.ifl_ui_shield, "Screenshot shield",
                "درع لقطة الشاشة");
        t(R.string.ifl_ui_shield_d, "No screenshot alerts are sent",
                "لا تُرسل تنبيهات عند أخذ لقطة");
        t(R.string.ifl_ui_source, "Source code",
                "الكود المصدري");
        t(R.string.ifl_ui_taps, "Trace taps",
                "تتبع اللمسات");
        t(R.string.ifl_ui_trace, "Trace log",
                "سجل التتبع");
        t(R.string.ifl_ui_trace_d, "Screens and network paths, no content",
                "الشاشات ومسارات الشبكة دون المحتوى");
        t(R.string.ifl_ui_typing, "Hide typing",
                "إخفاء جارٍ الكتابة");
        t(R.string.ifl_ui_typing_d, "Others do not see that you are typing",
                "لا يرى الطرف الآخر أنك تكتب");
        t(R.string.ifl_ui_viewonce, "Keep view-once media",
                "إبقاء الصور والبصمات الذاتية");
        t(R.string.ifl_ui_viewonce_d, "Photos and voice messages received after this stay replayable and savable. Restart Instagram",
                "ما يصلك بعد التفعيل يبقى قابلاً لإعادة الفتح والحفظ. أعد تشغيل انستجرام");
        t(R.string.ifl_viewonce_on, "View-once media stays: ON (tap to turn off)",
                "إبقاء الوسائط ذاتية الاختفاء: مفعّل (اضغط للإيقاف)");
        t(R.string.ifl_voice_another, "Another file",
                "ملف آخر");
        t(R.string.ifl_voice_convert_error, "Could not convert this file: %1$s",
                "تعذّر تحويل هذا الملف: %1$s");
        t(R.string.ifl_voice_converting, "Converting audio…",
                "جارٍ تحويل الصوت…");
        t(R.string.ifl_voice_left_chat, "You left the chat, pick the file again.",
                "غادرت المحادثة، اختر الملف من جديد.");
        t(R.string.ifl_voice_not_ready, "Open a chat in Instagram first, then try again.",
                "افتح محادثة في إنستغرام أولًا ثم أعد المحاولة.");
        t(R.string.ifl_voice_play, "▶ Play",
                "▶ استماع");
        t(R.string.ifl_voice_send, "Send",
                "إرسال");
        t(R.string.ifl_voice_send_failed, "Send failed: %1$s",
                "فشل الإرسال: %1$s");
        t(R.string.ifl_voice_sent, "Sent as voice message.",
                "تم الإرسال كبصمة صوتية.");
        t(R.string.ifl_voice_stop, "■ Stop",
                "■ إيقاف");
        t(R.string.ifl_voice_tile_title, "Send audio file as voice message",
                "إرسال ملف صوتي كبصمة");
        t(R.string.ifl_voice_too_short, "Audio is too short (minimum 1 second).",
                "المقطع قصير جدًا (الحد الأدنى ثانية واحدة).");
        t(R.string.ifl_welcome_close, "Close",
                "إغلاق");
        t(R.string.ifl_welcome_message, "Updates and support for this build are shared in the %1$s channel.",
                "تحديثات ودعم هذا الإصدار تنكتب بقناة %1$s");
        t(R.string.ifl_welcome_open, "Open channel",
                "فتح القناة");
        t(R.string.ifl_welcome_title, "Welcome",
                "أهلاً وسهلاً");
        t(R.string.ifl_sf_title, "Story fonts",
                "خطوط الستوري");
        t(R.string.ifl_sf_desc, "Your own .ttf and .otf fonts next to Instagram's story fonts",
                "خطوطك ‎.ttf و ‎.otf بجانب خطوط الستوري الأصلية");
        t(R.string.ifl_sf_hint, "Pick as many fonts as you like at once, or a whole folder. In the story text tool your fonts appear right above Instagram's fonts. Long-press a font here to delete it.",
                "اختر أي عدد من الخطوط دفعة واحدة، أو مجلداً كاملاً. في أداة النص بالستوري تظهر خطوطك فوق خطوط انستغرام مباشرة. اضغط مطولاً على أي خط هنا لحذفه.");
        t(R.string.ifl_sf_add_files, "Add fonts",
                "إضافة خطوط");
        t(R.string.ifl_sf_add_folder, "Add a folder",
                "إضافة مجلد");
        t(R.string.ifl_sf_delete_all, "Delete all",
                "حذف الكل");
        t(R.string.ifl_sf_count, "%1$d fonts",
                "عدد الخطوط: %1$d");
        t(R.string.ifl_sf_empty, "No fonts yet. Add .ttf or .otf files.",
                "لا توجد خطوط بعد. أضف ملفات ‎.ttf أو ‎.otf");
        t(R.string.ifl_sf_progress, "Adding %1$d of %2$d…",
                "جارٍ الإضافة %1$d من %2$d…");
        t(R.string.ifl_sf_scanning, "Looking for fonts in the folder… %1$d found",
                "جارٍ البحث عن الخطوط في المجلد… وُجد %1$d");
        t(R.string.ifl_sf_done, "Added %1$d · already there %2$d · rejected %3$d",
                "أُضيف %1$d · موجود مسبقاً %2$d · مرفوض %3$d");
        t(R.string.ifl_sf_only, "Only .ttf and .otf font files are accepted.",
                "تُقبل فقط ملفات الخطوط ‎.ttf و ‎.otf");
        t(R.string.ifl_sf_delete_one, "Delete this font?",
                "حذف هذا الخط؟");
        t(R.string.ifl_sf_delete_all_q, "Delete all %1$d fonts?",
                "حذف كل الخطوط (%1$d)؟");
        t(R.string.ifl_sf_yes_delete, "Delete",
                "حذف");
        t(R.string.ifl_sf_cancel, "Cancel",
                "إلغاء");
        t(R.string.ifl_sf_busy, "Please wait until the current import finishes",
                "انتظر حتى تنتهي الإضافة الحالية");
        t(R.string.ifl_reel_save, "Save reel",
                "تحميل الريلز");
        t(R.string.ifl_audio_save, "Save sound",
                "تحميل الصوت");
        t(R.string.ifl_bio_text, "Bio: copy, select, translate",
                "البايو: نسخ وتحديد وترجمة");
        t(R.string.ifl_account_info, "Account info",
                "معلومات الحساب");
        t(R.string.ifl_account_copy_id, "Copy ID",
                "نسخ الـ ID");
        t(R.string.ifl_account_id_unknown, "not loaded yet (pull the profile down to refresh it)",
                "لم يُحمَّل بعد (اسحب الصفحة للأسفل لتحديثها)");
        t(R.string.ifl_account_joined_hint, "Join date: in Instagram's own '...' menu of the profile, 'About this account'.",
                "تاريخ الانضمام: من قائمة '...' في الحساب ثم 'حول هذا الحساب'.");
        t(R.string.ifl_reel_info, "Reel info",
                "معلومات الريلز");
        t(R.string.ifl_reel_info_loading, "Reading the video file…",
                "جارٍ قراءة ملف الفيديو…");
        t(R.string.ifl_reel_info_novideo, "The video file was not found: let the reel play a moment and try again.",
                "لم يُعثر على ملف الفيديو: شغّل الريلز لحظة ثم أعد المحاولة.");
        t(R.string.ifl_reel_info_video, "Video",
                "الفيديو");
        t(R.string.ifl_reel_info_audio, "Sound",
                "الصوت");
        t(R.string.ifl_reel_info_expires, "Link valid until",
                "الرابط صالح حتى");
        t(R.string.ifl_ui_threads, "Hide Threads in the feed",
                "إخفاء ثريدز من الموجز");
        t(R.string.ifl_ui_threads_d, "Folds away the Threads cards Instagram puts between posts",
                "يخفي بطاقات ثريدز التي يضعها انستغرام بين المنشورات");
        t(R.string.ifl_ui_badge, "Verified badge on my account",
                "علامة التوثيق على حسابي");
        t(R.string.ifl_ui_badge_d, "Shows the blue badge on your own account, only on this phone. Restart Instagram after switching.",
                "تظهر العلامة الزرقاء على حسابك أنت فقط وعلى هذا الهاتف فقط. أعد تشغيل انستغرام بعد التغيير.");
        t(R.string.ifl_voice_save_item, "Save voice message",
                "حفظ البصمة");
        t(R.string.ifl_voice_forward, "Forward to another chat",
                "إعادة إرسال البصمة لمحادثة أخرى");
        t(R.string.ifl_voice_forward_pick, "Open the chat to send the voice message to",
                "افتح المحادثة التي تريد إرسال البصمة إليها");
        t(R.string.ifl_hidden_title, "Hidden chats",
                "المحادثات المخفية");
        t(R.string.ifl_hidden_settings_d, "Secret code, notifications, unhide",
                "الرمز السري، الإشعارات، إلغاء الإخفاء");
        t(R.string.ifl_hidden_hide, "Hide chat",
                "إخفاء المحادثة");
        t(R.string.ifl_hidden_noname, "Could not read this chat's name; try again",
                "تعذّر قراءة اسم المحادثة، أعد المحاولة");
        t(R.string.ifl_hidden_done, "'%1$s' is hidden. Type %2$s in the inbox search to see it.",
                "تم إخفاء «%1$s». اكتب %2$s في بحث الخاص لرؤيتها.");
        t(R.string.ifl_hidden_empty, "No hidden chats",
                "لا توجد محادثات مخفية");
        t(R.string.ifl_hidden_open, "Open",
                "فتح");
        t(R.string.ifl_hidden_unhide, "Unhide",
                "إلغاء الإخفاء");
        t(R.string.ifl_hidden_unhidden, "'%1$s' is visible again",
                "«%1$s» ظاهرة من جديد");
        t(R.string.ifl_hidden_code_change, "Secret code: %1$s",
                "الرمز السري: %1$s");
        t(R.string.ifl_hidden_code_title, "New secret code",
                "رمز سري جديد");
        t(R.string.ifl_hidden_code_short, "At least 3 characters",
                "3 أحرف على الأقل");
        t(R.string.ifl_hidden_notif_mask, "Notifications: shown without name or text",
                "الإشعارات: تظهر بدون اسم ولا نص");
        t(R.string.ifl_hidden_notif_mute, "Notifications: fully muted",
                "الإشعارات: مكتومة تماماً");
        t(R.string.ifl_hidden_unhide_all, "Unhide all (%1$d)",
                "إلغاء إخفاء الكل (%1$d)");
        t(R.string.ifl_hidden_lock_failed, "The fingerprint / screen lock could not be shown",
                "تعذّر عرض البصمة أو قفل الشاشة");
        t(R.string.ifl_ui_dates, "Full dates in chats",
                "التاريخ الكامل في المحادثات");
        t(R.string.ifl_ui_dates_d, "Message times show the date: 2010/11/11 8:30",
                "أوقات الرسائل تظهر مع التاريخ: 2010/11/11 8:30");
        t(R.string.ifl_ui_quality, "Highest video quality",
                "أعلى دقة للفيديو والريلز");
        t(R.string.ifl_ui_quality_d, "Reels and videos always play in their best quality (uses more data). Restart Instagram after switching.",
                "تشتغل الريلز والفيديوهات دائماً بأعلى دقة (تستهلك بيانات أكثر). أعد تشغيل انستغرام بعد التغيير.");
        t(R.string.ifl_hidden_confirm, "Hide the chat '%1$s'?",
                "إخفاء محادثة «%1$s»؟");
        t(R.string.ifl_story_mentions, "Mentioned accounts",
                "الحسابات المذكورة");
        t(R.string.ifl_story_no_mentions, "No mentioned accounts in this story",
                "لا توجد حسابات مذكورة في هذه القصة");
        t(R.string.ifl_dm_alert_deleted, "Message deleted",
                "تم حذف رسالة");
        t(R.string.ifl_dm_alert_edited, "Message edited",
                "تم تعديل رسالة");
        t(R.string.ifl_ui_dmalerts, "Deleted/edited message alerts",
                "إشعار الرسائل المحذوفة والمعدّلة");
        t(R.string.ifl_ui_dmalerts_d, "A notification with the message when someone deletes or edits it; tap it to open the message",
                "إشعار يحتوي على الرسالة عند حذفها أو تعديلها، والضغط عليه يفتح الرسالة بتفاصيلها");
        t(R.string.ifl_ui_threads_profile, "Hide Threads on profiles",
                "إخفاء الثريدز في الملفات الشخصية");
        t(R.string.ifl_ui_threads_profile_d, "Removes the Threads badge, chip and link from profiles",
                "يزيل شارة الثريدز ورابطه من الملفات الشخصية");
        t(R.string.ifl_account_share, "Share profile",
                "مشاركة الحساب");
        t(R.string.ifl_account_pronouns, "Pronouns",
                "الضمائر");
        t(R.string.ifl_account_bio, "Bio",
                "النبذة");
        t(R.string.ifl_account_link, "Profile link",
                "رابط الحساب");
        t(R.string.ifl_account_joined, "Date joined",
                "تاريخ الانضمام");
        t(R.string.ifl_comment_media, "Save comment pictures and stickers",
                "حفظ صور وملصقات التعليقات");
        t(R.string.ifl_comment_media_title, "Comment pictures and stickers",
                "صور وملصقات التعليقات");
        t(R.string.ifl_reel_caption, "Caption",
                "الوصف");
        t(R.string.ifl_reel_link_video, "Video link",
                "رابط الفيديو");
        t(R.string.ifl_reel_link_audio, "Sound link",
                "رابط الصوت");
        t(R.string.ifl_ui_trace_deep, "Deep trace",
                "التتبع العميق");
        t(R.string.ifl_ui_trace_deep_d, "Reports include the words on screens, every Venista step, crashes and the full app log of this run",
                "التقرير يشمل نصوص الشاشات وكل خطوة من خطوات Venista والانهيارات وسجل التطبيق الكامل لهذا التشغيل");
        t(R.string.ifl_msg_info, "Message info",
                "معلومات الرسالة");
        t(R.string.ifl_msg_info_pick, "Which message?",
                "أي رسالة؟");
        t(R.string.ifl_msg_info_type, "Type",
                "النوع");
        t(R.string.ifl_msg_info_time, "Sent",
                "وقت الإرسال");
        t(R.string.ifl_msg_info_text, "Text",
                "النص");
        t(R.string.ifl_msg_info_sender, "Sender id",
                "معرّف المرسل");
        t(R.string.ifl_ui_people_sugg, "Hide people suggestions",
                "إخفاء اقتراحات الأشخاص");
        t(R.string.ifl_ui_people_sugg_d, "Explore people under profiles and its button, suggested accounts in the feed and under the chats",
                "استكشاف الأشخاص تحت الملفات وزره، والحسابات المقترحة بالرئيسية وتحت المحادثات");
        t(R.string.ifl_ui_hide_subs, "Hide subscriptions",
                "إخفاء الاشتراكات");
        t(R.string.ifl_ui_hide_subs_d, "The Subscriptions section in Settings and activity",
                "قسم الاشتراكات في الإعدادات والنشاط");
        t(R.string.ifl_ui_hide_meta, "Hide Also from Meta",
                "إخفاء «أيضًا من Meta»");
        t(R.string.ifl_ui_hide_meta_d, "Threads, Edits and More from Meta in Settings and activity",
                "Threads وEdits والمزيد من Meta في الإعدادات والنشاط");
        t(R.string.ifl_dl_cancelled, "Download cancelled",
                "تم إلغاء التحميل");
        t(R.string.ifl_dl_done, "Saved to the gallery",
                "تم الحفظ في المعرض");
        t(R.string.ifl_dl_failed, "Download failed",
                "فشل التحميل");
        t(R.string.ifl_dl_waiting, "Starting…",
                "جارٍ البدء…");
        t(R.string.ifl_dl_cancel, "Cancel",
                "إلغاء");
        t(R.string.ifl_dl_channel, "Downloads",
                "التنزيلات");
        t(R.string.ifl_dl_video, "Downloading video",
                "تحميل فيديو");
        t(R.string.ifl_dl_audio, "Downloading audio",
                "تحميل صوت");
        t(R.string.ifl_dl_image, "Downloading picture",
                "تحميل صورة");
        t(R.string.ifl_account_hidden, "Hidden data from Instagram",
                "بيانات مخفية من انستغرام");
        t(R.string.ifl_follow_hidden, "Show hidden info",
                "عرض المعلومات المخفية");
        t(R.string.ifl_follow_not_loaded, "No data yet: scroll the list a little",
                "لا توجد بيانات بعد: مرّر القائمة قليلًا");
        t(R.string.ifl_hidden_search, "Search chats",
                "بحث بالمحادثات");
        t(R.string.ifl_hidden_section_hidden, "HIDDEN",
                "المحادثات المخفية");
        t(R.string.ifl_hidden_section_all, "ALL CHATS (tap to hide)",
                "كل المحادثات (اضغط للإخفاء)");
        t(R.string.ifl_hidden_show, "Show",
                "إظهار");
        t(R.string.ifl_hidden_hide_short, "Hide",
                "إخفاء");
        t(R.string.ifl_chat_info, "Chat info",
                "معلومات المحادثة");
        t(R.string.ifl_chat_info_name, "Name",
                "الاسم");
        t(R.string.ifl_follows_you, "Follows you",
                "يتابعك");
        t(R.string.ifl_not_follows_you, "Doesn't follow you",
                "لا يتابعك");
        t(R.string.ifl_hidden_open_search, "Could not open it directly: search its name in the chats search",
                "تعذّر فتحها مباشرة: ابحث عن اسمها في بحث المحادثات");
        t(R.string.ifl_post_info, "Post info",
                "معلومات المنشور");
        t(R.string.ifl_post_media, "Content",
                "المحتوى");
        t(R.string.ifl_post_place, "Place / label",
                "المكان / التصنيف");
        t(R.string.ifl_post_author, "Author",
                "الناشر");
        t(R.string.ifl_archive_title, "Venista archive",
                "أرشيف Venista");
        t(R.string.ifl_archive_d, "Downloads log, deleted and edited messages, accounts data; export as a page",
                "سجل التحميلات، الرسائل المحذوفة والمعدلة، بيانات الحسابات؛ مع التصدير كصفحة");
        t(R.string.ifl_archive_downloads, "Downloads",
                "التحميلات");
        t(R.string.ifl_archive_messages, "Deleted & edited",
                "المحذوف والمعدّل");
        t(R.string.ifl_archive_people, "Accounts data",
                "بيانات الحسابات");
        t(R.string.ifl_archive_export, "Export ⤴",
                "تصدير ⤴");
        t(R.string.ifl_archive_before, "Before",
                "قبل");
        t(R.string.ifl_archive_seen, "Seen",
                "شوهد");
        t(R.string.ifl_archive_empty, "Nothing here yet",
                "لا يوجد شيء بعد");
        t(R.string.ifl_archive_exported, "Saved to %1$s",
                "تم الحفظ في %1$s");
        t(R.string.ifl_theme_title, "App theme",
                "مظهر التطبيق");
        t(R.string.ifl_theme_d, "Dark, light or as the phone, for Instagram only",
                "داكن أو فاتح أو حسب الهاتف، لانستغرام فقط");
        t(R.string.ifl_theme_dark, "Dark",
                "داكن");
        t(R.string.ifl_theme_light, "Light",
                "فاتح");
        t(R.string.ifl_theme_system, "As the phone",
                "حسب الهاتف");
        t(R.string.ifl_theme_done, "Applied: if a screen keeps the old look, close Instagram and open it again",
                "تم التطبيق: إذا بقيت شاشة بالمظهر القديم أغلق انستغرام وافتحه من جديد");
        t(R.string.ifl_account_save_pic, "Save profile picture",
                "تحميل صورة الملف الشخصي");
        t(R.string.ifl_ui_story_mentions, "Story mentions mark",
                "علامة منشنات الستوري");
        t(R.string.ifl_ui_story_mentions_d, "An @ mark with the number of mentioned accounts between the name and the time, also hidden ones; tap it for the list",
                "علامة @ بعدد الحسابات المذكورة بين الاسم والوقت حتى المخفية، اضغطها لعرض القائمة");
        t(R.string.ifl_fx_none, "✕",
                "✕");
        t(R.string.ifl_fx_shadow, "Shadow",
                "ظل");
        t(R.string.ifl_fx_outline, "Outline",
                "حدود");
        t(R.string.ifl_fx_glow, "Glow",
                "توهج");
        t(R.string.ifl_fx_neon, "Neon",
                "نيون");
        t(R.string.ifl_fx_dark_box, "Dark box",
                "خلفية داكنة");
        t(R.string.ifl_fx_light_box, "Light box",
                "خلفية فاتحة");
        t(R.string.ifl_fx_gradient, "Gradient",
                "تدرج");
        t(R.string.ifl_fx_3d, "3D",
                "ثلاثي الأبعاد");
        t(R.string.ifl_archive_visits, "Visits & searches",
                "الزيارات والبحث");
        t(R.string.ifl_visit_stayed, "stayed %1$s",
                "البقاء %1$s");
        t(R.string.ifl_ui_visits, "Visits and searches log",
                "سجل الزيارات والبحث");
        t(R.string.ifl_ui_visits_d, "Keeps the profiles you open and what you type in search, with all details, in the archive",
                "يحفظ الحسابات التي تفتحها وما تكتبه في البحث بكل التفاصيل داخل الأرشيف");
        t(R.string.ifl_look_title, "Theme & fonts",
                "السمات والخطوط");
        t(R.string.ifl_look_d, "Theme, text font, emoji font and story fonts with all their details",
                "السمة وخط النص وخط الإيموجي وخطوط الستوري مع كل التفاصيل");
        t(R.string.ifl_look_chosen, "Chosen for Instagram",
                "المختارة لإنستجرام");
        t(R.string.ifl_look_now, "In use now",
                "المستخدمة الآن");
        t(R.string.ifl_look_phone, "Phone theme",
                "سمة الهاتف");
        t(R.string.ifl_look_how, "Applied by",
                "تُطبق عبر");
        t(R.string.ifl_look_old_android, "Needs Android 12 or newer",
                "تحتاج أندرويد 12 أو أحدث");
        t(R.string.ifl_look_change, "Change",
                "تغيير");
        t(R.string.ifl_look_emoji_mode, "Emoji drawn by",
                "الإيموجي يُرسم بواسطة");
        t(R.string.ifl_look_emoji_user, "Your emoji font (everywhere, also pictures of emoji)",
                "خط الإيموجي الخاص بك (في كل مكان حتى صور الإيموجي)");
        t(R.string.ifl_look_emoji_phone, "The phone's emoji",
                "إيموجي الهاتف");
        t(R.string.ifl_look_count, "Fonts added",
                "الخطوط المضافة");
        t(R.string.ifl_look_effects, "Text effects in stories",
                "تأثيرات النص في الستوري");
        t(R.string.ifl_look_effects_d, "Shadow, outline, glow, neon, dark and light backgrounds, gradient, 3D — above the font bar",
                "ظل، حدود، توهج، نيون، خلفية داكنة وفاتحة، تدرج، ثلاثي الأبعاد — فوق شريط الخطوط");
        t(R.string.ifl_look_open, "Open",
                "فتح");
        t(R.string.ifl_look_file, "File",
                "الملف");
        t(R.string.ifl_look_none, "Not chosen (Instagram's font)",
                "غير محدد (خط إنستجرام)");
        t(R.string.ifl_look_size, "Size",
                "الحجم");
        t(R.string.ifl_look_kind, "Type",
                "النوع");
        t(R.string.ifl_look_draws, "Can draw",
                "يدعم رسم");
        t(R.string.ifl_trash_title, "Trash",
                "سلة المهملات");
        t(R.string.ifl_trash_unknown, "This chat was not found in Instagram's chat list yet",
                "لم يتم العثور على هذه المحادثة في قائمة المحادثات بعد");
        t(R.string.ifl_trash_empty, "No deleted or edited messages saved in this chat",
                "لا توجد رسائل محذوفة أو معدلة محفوظة في هذه المحادثة");
        t(R.string.ifl_trash_all, "Whole saved chat",
                "المحادثة المحفوظة كاملة");
        t(R.string.ifl_trash_sent, "Sent:",
                "أُرسلت:");
        t(R.string.ifl_trash_gone, "Deleted / noticed:",
                "حُذفت / رُصدت:");
        t(R.string.ifl_trash_sender, "Sender:",
                "المرسل:");
        t(R.string.ifl_mc_title, "MetaConfig settings",
                "إعدادات MetaConfig");
        t(R.string.ifl_mc_short, "Import, export and view mc_overrides.json",
                "استيراد وتصدير وعرض ملف mc_overrides.json");
        t(R.string.ifl_mc_desc, "Instagram reads its hidden feature switches from files/mobileconfig/mc_overrides.json when it starts. Import a preset here (the old file is backed up first), then restart Instagram.",
                "يقرأ إنستجرام مفاتيح الميزات المخفية من الملف files/mobileconfig/mc_overrides.json عند التشغيل. استورد ملف الإعدادات هنا (تُحفظ نسخة احتياطية من القديم أولاً) ثم أعد تشغيل إنستجرام.");
        t(R.string.ifl_mc_current, "Current file",
                "الملف الحالي");
        t(R.string.ifl_mc_changed, "Last changed",
                "آخر تعديل");
        t(R.string.ifl_mc_entries, "Values it sets",
                "عدد القيم");
        t(R.string.ifl_mc_none, "None",
                "لا يوجد");
        t(R.string.ifl_mc_backup, "Backup from",
                "نسخة احتياطية بتاريخ");
        t(R.string.ifl_mc_actions, "Actions",
                "الإجراءات");
        t(R.string.ifl_mc_import, "Import a file",
                "استيراد ملف");
        t(R.string.ifl_mc_view, "View contents",
                "عرض المحتوى");
        t(R.string.ifl_mc_export, "Export to Downloads",
                "تصدير إلى التنزيلات");
        t(R.string.ifl_mc_remove, "Remove the file",
                "حذف الملف");
        t(R.string.ifl_mc_restore, "Restore the backup",
                "استعادة النسخة الاحتياطية");
        t(R.string.ifl_mc_restart, "Restart Instagram",
                "إعادة تشغيل إنستجرام");
        t(R.string.ifl_mc_restart_q, "Restart Instagram now so the settings take effect?",
                "إعادة تشغيل إنستجرام الآن حتى تُطبق الإعدادات؟");
        t(R.string.ifl_mc_folder, "files/mobileconfig folder",
                "مجلد files/mobileconfig");
        t(R.string.ifl_mc_imported, "Imported: %1$s values",
                "تم الاستيراد: %1$s قيمة");
        t(R.string.ifl_mc_bad, "Not a valid JSON file",
                "الملف ليس JSON صالحاً");
        t(R.string.ifl_mc_done, "Done",
                "تم");
        t(R.string.ifl_bulk_all_stories, "Save all stories",
                "تحميل كل الستوريات");
        t(R.string.ifl_bulk_all_pages, "Save all pages",
                "تحميل كل الصور");
        t(R.string.ifl_bulk_stories, "Saving the stories of @%1$s",
                "جارِ تحميل ستوريات @%1$s");
        t(R.string.ifl_bulk_carousel, "Saving every page of the post",
                "جارِ تحميل كل صفحات المنشور");
        t(R.string.ifl_bulk_none, "Nothing found to save yet: open it first and try again",
                "لم يُعثر على شيء للتحميل بعد: افتحه أولاً ثم حاول مجدداً");
        t(R.string.ifl_bulk_done, "Saved %1$s",
                "تم التحميل %1$s");
        t(R.string.ifl_ui_h264, "Convert videos to H.264",
                "تحويل الفيديو إلى H.264");
        t(R.string.ifl_ui_h264_d, "Saved reels and stories in AV1/VP9 are converted so every gallery, player and WhatsApp plays them",
                "تحويل الريلز والستوريات المحفوظة بصيغة AV1/VP9 حتى تشتغل بكل معرض ومشغل وواتساب");
        t(R.string.ifl_ui_dm_media, "Keep media of deleted messages",
                "حفظ وسائط الرسائل المحذوفة");
        t(R.string.ifl_ui_dm_media_d, "Keeps a copy of recent chat pictures, videos and voice notes; when one is unsent or vanishes it goes to the gallery (Venista/Deleted)",
                "يحفظ نسخة من صور وفيديوهات وبصمات الرسائل الحديثة، وإذا انحذفت أو اختفت تنحفظ بالمعرض (Venista/Deleted)");
        t(R.string.ifl_ui_sugg_posts, "Hide suggested posts",
                "إخفاء المنشورات المقترحة");
        t(R.string.ifl_ui_sugg_posts_d, "Only posts of accounts you follow in the home feed",
                "فقط منشورات الحسابات التي تتابعها في الصفحة الرئيسية");
        t(R.string.ifl_ui_counts, "Hide numbers",
                "إخفاء الأرقام");
        t(R.string.ifl_ui_counts_d, "Followers, following, posts and like counts",
                "المتابعون والمتابَعون والمنشورات وعدد الإعجابات");
        t(R.string.ifl_ui_tabs, "Bottom tabs",
                "أزرار الشريط السفلي");
        t(R.string.ifl_ui_tabs_d, "Choose which tabs to hide",
                "اختر الأزرار التي تريد إخفاءها");
        t(R.string.ifl_tab_reels, "Reels",
                "ريلز");
        t(R.string.ifl_tab_messages, "Messages",
                "الرسائل");
        t(R.string.ifl_tab_search, "Search",
                "البحث");
        t(R.string.ifl_tab_create, "Create",
                "إنشاء");
        t(R.string.ifl_tab_camera, "Camera",
                "الكاميرا");
        t(R.string.ifl_usage_title, "Usage statistics",
                "إحصائيات الاستخدام");
        t(R.string.ifl_usage_d, "Time spent in Instagram per day and per part",
                "الوقت المقضي بإنستجرام يومياً ولكل قسم");
        t(R.string.ifl_usage_today, "Today",
                "اليوم");
        t(R.string.ifl_usage_opens, "Opened %1$s times",
                "فُتح %1$s مرة");
        t(R.string.ifl_usage_week, "Last 7 days",
                "آخر 7 أيام");
        t(R.string.ifl_usage_avg, "Daily average %1$s",
                "المعدل اليومي %1$s");
        t(R.string.ifl_usage_reels, "Reels",
                "ريلز");
        t(R.string.ifl_usage_stories, "Stories",
                "الستوري");
        t(R.string.ifl_usage_messages, "Messages",
                "الرسائل");
        t(R.string.ifl_usage_home, "Home",
                "الرئيسية");
        t(R.string.ifl_usage_search, "Search & explore",
                "البحث والاستكشاف");
        t(R.string.ifl_usage_profiles, "Profiles",
                "الملفات الشخصية");
        t(R.string.ifl_usage_other, "Other",
                "أخرى");
        t(R.string.ifl_lock_title, "Locked chat",
                "محادثة مقفلة");
        t(R.string.ifl_lock_cover, "Locked chat — tap to unlock",
                "محادثة مقفلة — اضغط لفتحها");
        t(R.string.ifl_lock_on, "Lock this chat with fingerprint",
                "قفل المحادثة بالبصمة");
        t(R.string.ifl_lock_off, "Remove the chat lock",
                "إزالة قفل المحادثة");
        t(R.string.ifl_lock_done_on, "Chat locked",
                "تم قفل المحادثة");
        t(R.string.ifl_lock_done_off, "Chat lock removed",
                "تمت إزالة القفل");
        t(R.string.ifl_msg_copy_part, "Copy part of the text",
                "نسخ جزء من النص");
        t(R.string.ifl_msg_translate, "Translate",
                "ترجمة");
        t(R.string.ifl_trash_media_saved, "media kept (gallery: Venista/Deleted)",
                "الوسائط محفوظة (المعرض: Venista/Deleted)");
        t(R.string.ifl_rec_note_send, "Save and send",
                "حفظ وإرسال");
        t(R.string.ifl_fonts_repo_title, "Fonts & emoji store",
                "متجر الخطوط والإيموجي");
        t(R.string.ifl_fonts_repo_short, "Browse fonts and emoji sets with a preview, download and apply",
                "تصفح الخطوط ومجموعات الإيموجي مع معاينة وحمّلها وطبّقها");
        t(R.string.ifl_fonts_repo_desc, "Previews load without downloading the whole font; tapping download fetches it in the background with a progress bar, then sets it.",
                "المعاينة تظهر دون تحميل الخط كاملاً؛ الضغط على تحميل يجلبه في الخلفية مع شريط تقدم ثم يطبّقه.");
        t(R.string.ifl_fonts_repo_loading, "Loading…",
                "جارٍ التحميل…");
        t(R.string.ifl_fonts_repo_empty, "No items in the store yet",
                "لا توجد عناصر في المتجر بعد");
        t(R.string.ifl_fonts_repo_failed, "Couldn't reach the store — check your connection",
                "تعذّر الوصول للمتجر — تحقق من اتصالك");
        t(R.string.ifl_fonts_repo_download, "Download",
                "تحميل");
        t(R.string.ifl_fonts_repo_downloading, "Downloading…",
                "جارٍ التحميل…");
        t(R.string.ifl_fonts_repo_applied, "Applied ✓",
                "مطبّق ✓");
        t(R.string.ifl_trace_unlocked, "Activity logging unlocked",
                "تم فتح تسجيل النشاط");
        t(R.string.ifl_ui_h_follow, "Hide Follow on feed posts",
                "إخفاء زر المتابعة على منشورات الصفحة");
        t(R.string.ifl_ui_h_follow_d, "Takes the Follow/Subscribe button off posts in the feed",
                "يشيل زر المتابعة/الاشتراك من المنشورات");
        t(R.string.ifl_ui_h_comment, "Hide the comment button",
                "إخفاء زر التعليق");
        t(R.string.ifl_ui_h_comment_d, "Takes the comment button off feed posts",
                "يشيل زر التعليق من المنشورات");
        t(R.string.ifl_ui_h_like, "Hide the like button (feed)",
                "إخفاء زر الإعجاب (الصفحة)");
        t(R.string.ifl_ui_h_like_d, "Takes the like button off feed posts",
                "يشيل زر الإعجاب من المنشورات");
        t(R.string.ifl_ui_h_share, "Hide the share button (feed)",
                "إخفاء زر المشاركة (الصفحة)");
        t(R.string.ifl_ui_h_share_d, "Takes the share button off feed posts",
                "يشيل زر المشاركة من المنشورات");
        t(R.string.ifl_ui_h_reel_share, "Hide the share button on reels",
                "إخفاء زر المشاركة على الريلز");
        t(R.string.ifl_ui_h_reel_share_d, "Takes the share/repost button off reels",
                "يشيل زر المشاركة من الريلز");
        t(R.string.ifl_ui_h_reel_like, "Hide the like button on reels",
                "إخفاء زر الإعجاب على الريلز");
        t(R.string.ifl_ui_h_reel_like_d, "Takes the like button off reels",
                "يشيل زر الإعجاب من الريلز");
        t(R.string.ifl_ui_h_line, "Hide the line under names",
                "إخفاء السطر تحت الأسماء");
        t(R.string.ifl_ui_h_line_d, "Takes the song, place and suggestion labels off the line under the name",
                "يشيل الأغنية والمكان والاقتراحات من السطر تحت الاسم");
        t(R.string.ifl_ui_h_story_reply, "Hide the reply box on stories",
                "إخفاء صندوق الرد على الستوري");
        t(R.string.ifl_ui_h_story_reply_d, "Takes the message box off the bottom of stories and reels",
                "يشيل صندوق الرسالة من أسفل الستوري والريلز");
        t(R.string.ifl_ui_h_reel_sugg, "Hide suggested accounts in Reels",
                "إخفاء الحسابات المقترحة في الريلز");
        t(R.string.ifl_ui_h_reel_sugg_d, "Leaves out the cards of accounts to follow between reels",
                "يشيل بطاقات الحسابات المقترحة بين الريلز");
        t(R.string.ifl_ui_h_audio, "Hide the audio icon on posts",
                "إخفاء أيقونة الصوت على المنشورات");
        t(R.string.ifl_ui_h_audio_d, "Takes the speaker icon off videos in the feed",
                "يشيل أيقونة السماعة من فيديوهات الصفحة");
        t(R.string.ifl_ui_h_gifs, "Hide GIFs in comments",
                "إخفاء الصور المتحركة في التعليقات");
        t(R.string.ifl_ui_h_gifs_d, "Takes GIFs and the GIF button out of comments",
                "يشيل الصور المتحركة وزرها من التعليقات");
        t(R.string.ifl_ui_h_highlights, "Hide highlights on profiles",
                "إخفاء القصص المميزة بالملفات");
        t(R.string.ifl_ui_h_highlights_d, "Takes the highlights row off profiles",
                "يشيل صف القصص المميزة من الملفات الشخصية");
        t(R.string.ifl_ui_h_cemoji, "Hide the comment emoji row",
                "إخفاء صف الإيموجي فوق التعليق");
        t(R.string.ifl_ui_h_cemoji_d, "Takes the quick emoji row off above the comment box",
                "يشيل صف الإيموجي السريع فوق صندوق التعليق");
        t(R.string.ifl_ui_h_notes, "Hide the notes row in Messages",
                "إخفاء صف الملاحظات بالرسائل");
        t(R.string.ifl_ui_h_notes_d, "Takes the notes row off the top of Messages",
                "يشيل صف الملاحظات من أعلى الرسائل");
        t(R.string.ifl_ui_h_dmsearch, "Hide the search bar in Messages",
                "إخفاء شريط البحث بالرسائل");
        t(R.string.ifl_ui_h_dmsearch_d, "Takes the search bar off the top of Messages",
                "يشيل شريط البحث من أعلى الرسائل");
        t(R.string.ifl_ui_h_metaai, "Hide Meta AI",
                "إخفاء Meta AI");
        t(R.string.ifl_ui_h_metaai_d, "Removes Meta AI from search bars, messages and menus",
                "يشيل Meta AI من البحث والرسائل والقوائم");
        t(R.string.ifl_ui_h_facepile, "Hide activity bubbles",
                "إخفاء فقاعات النشاط");
        t(R.string.ifl_ui_h_facepile_d, "Takes the little faces showing who liked/commented off posts",
                "يشيل الصور الصغيرة اللي تبيّن من أعجب/علّق");
        t(R.string.ifl_ui_h_edits, "Hide 'Made with Edits'",
                "إخفاء 'صُنع بـ Edits'");
        t(R.string.ifl_ui_h_edits_d, "Takes the Made with Edits label off posts and reels",
                "يشيل ملصق Made with Edits من المنشورات والريلز");
        t(R.string.ifl_ui_h_caption, "Hide captions",
                "إخفاء التعليقات التوضيحية");
        t(R.string.ifl_ui_h_caption_d, "Takes the caption text off feed posts and reels",
                "يشيل نص الوصف من المنشورات والريلز");
        t(R.string.ifl_ui_h_live, "Hide lives in Reels",
                "إخفاء البث المباشر بالريلز");
        t(R.string.ifl_ui_h_live_d, "Leaves out live broadcasts between reels",
                "يشيل البث المباشر بين الريلز");
        t(R.string.ifl_ui_h_seenlist, "Hide the story viewer count",
                "إخفاء عدد مشاهدي الستوري");
        t(R.string.ifl_ui_h_seenlist_d, "Takes the viewer count/list button off your own stories",
                "يشيل زر عدد/قائمة المشاهدين من ستورياتك");
        t(R.string.ifl_section_messages, "MESSAGES",
                "الرسائل");
        t(R.string.ifl_section_hiding, "HIDE ELEMENTS",
                "إخفاء العناصر");
        t(R.string.ifl_section_reels, "REELS & STORIES",
                "الريلز والستوري");
        t(R.string.ifl_back, "Back",
                "رجوع");
    }

    private Txt() {}

    private static void t(int id, String english, String arabic) {
        WORDS.put(id, new String[]{english, arabic});
    }

    public static void attach(Context context) {
        app = context.getApplicationContext();
    }

    public static String s(int id) {
        String[] words = WORDS.get(id);
        if (words != null) return words["ar".equals(Locale.getDefault().getLanguage()) ? 1 : 0];
        if ((id >>> 24) == 1) return Resources.getSystem().getString(id);
        return app == null ? "" : app.getString(id);
    }

    public static String s(int id, Object... args) {
        return String.format(Locale.US, s(id), args);
    }

    /** Lets callers wrap any label without caring whether it is already text. */
    public static CharSequence s(CharSequence text) {
        return text;
    }
}

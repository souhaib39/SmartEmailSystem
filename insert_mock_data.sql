-- تنظيف الجداول القديمة
TRUNCATE TABLE entities, classifications, emails, user_gmail RESTART IDENTITY CASCADE;

-- إضافة المستخدم التجريبي (مع الـ UID الخاص بك ليعمل على الأندرويد فوراً)
INSERT INTO user_gmail (id, firebase_uid, gmail_email, created_at, updated_at)
VALUES (1, 'O9chCX8ghda5RTbRGXuGDpsajz03', 'souhaiblaouedj6@gmail.com', NOW(), NOW());

-- إضافة رسائل إيميل تجريبية (4 رسائل تحاكي مستويات المعالجة)
INSERT INTO emails (id, user_id, gmail_id, thread_id, subject, from_email, to_email, snippet, labels, processed, received_at, created_at)
VALUES 
-- إيميل 1: مالي عاجل -> يحاكي الـ DEEP (الملخص + الـ Entities متوفرة)
(1, 1, 'msg_001', 'thread_001', 'CRITICAL: Stripe Account Charge Failure', 'billing@stripe.com', 'souhaib.dev.dz@gmail.com', 'We were unable to process your monthly subscription charge of $149.00 USD using the card ending in 4242.', 'UNREAD, INBOX, IMPORTANT', true, NOW() - INTERVAL '10 minutes', NOW()),

-- إيميل 2: إيميل عمل -> يحاكي الـ LIGHT (ملخص فقط بدون Entities)
(2, 1, 'msg_002', 'thread_002', 'Weekly Project Updates & Mobile Sync', 'manager.alex@company.com', 'souhaib.dev.dz@gmail.com', 'Please find attached the roadmap for Jetpack Compose UI components and Spring Boot integration for this week.', 'INBOX', true, NOW() - INTERVAL '2 hours', NOW()),

-- إيميل 3: إيميل ترويجي -> يحاكي الـ LIGHT (ملخص فقط بدون Entities)
(3, 1, 'msg_003', 'thread_003', '🔥 Udemy Mega Sale: 80% OFF Coding Courses', 'marketing@udemy.com', 'souhaib.dev.dz@gmail.com', 'Learn Spring Boot, Firebase, and Kotlin at a massive discount this week only!', 'CATEGORY_PROMOTIONS', true, NOW() - INTERVAL '1 day', NOW()),

-- إيميل 4: إيميل عشوائي ثقته منخفضة أو أولوية LOW -> يحاكي الـ NONE (لا ملخص ولا Entities)
(4, 1, 'msg_004', 'thread_004', 'Hello from an old friend', 'old.friend@gmail.com', 'souhaib.dev.dz@gmail.com', 'Just checking in on how you are doing lately. Catch up soon!', 'INBOX', true, NOW() - INTERVAL '2 days', NOW());

-- استبدل قسم الـ classifications بهذا لتجاوز القيد فوراً:
INSERT INTO classifications (id, email_id, category, priority, action_required, confidence_score, summary, processed_at)
VALUES 
-- 💡 تم تغيير 'REPLY' إلى 'NONE' لتجنب الـ Constraint Error
(1, 1, 'FINANCE', 'HIGH', 'NONE', 0.98, 'تنبيه مالي حرج من Stripe: فشل سحب اشتراك شهري بقيمة 149.00 دولار بسبب البطاقة البنكية، يتطلب تحديث بيانات الدفع.', NOW()),

(2, 2, 'WORK', 'MEDIUM', 'NONE', 0.92, 'تحديثات العمل الأسبوعية: مناقشة واجهات Jetpack Compose وربطها مع الـ Spring Boot.', NOW()),

(3, 3, 'PROMOTIONS', 'MEDIUM', 'NONE', 0.89, 'عرض ترويجي من منصة يوديمي بخصم 80% على دورات برمجة الجافا والكوتلن.', NOW()),

(4, 4, 'PERSONAL', 'LOW', 'NONE', 0.55, 'جاري تحليل الملخص بالذكاء الاصطناعي...', NOW());

-- إضافة الكيانات المستخرجة بالذكاء الاصطناعي (Entities) - فقط للإيميل الأول (DEEP)
INSERT INTO entities (id, email_id, entity_type, entity_value, normalized_value, start_position, end_position, source_text, created_at, updated_at)
VALUES 
(1, 1, 'ORGANIZATION', 'Stripe', 'Stripe Inc', 0, 0, 'AI_Model', NOW(), NOW()),
(2, 1, 'MONEY', '$149.00 USD', '149.00', 0, 0, 'AI_Model', NOW(), NOW());


-- تحديث الـ Sequences لضمان سلامة الـ Auto Increment مستقبلاً
SELECT setval(pg_get_serial_sequence('user_gmail', 'id'), COALESCE((SELECT MAX(id) FROM user_gmail), 1));
SELECT setval(pg_get_serial_sequence('emails', 'id'), COALESCE((SELECT MAX(id) FROM emails), 1));
SELECT setval(pg_get_serial_sequence('classifications', 'id'), COALESCE((SELECT MAX(id) FROM classifications), 1));
SELECT setval(pg_get_serial_sequence('entities', 'id'), COALESCE((SELECT MAX(id) FROM entities), 1));

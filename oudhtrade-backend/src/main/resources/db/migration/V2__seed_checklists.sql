INSERT INTO checklists (
    id, country, role_name, role_category, condition_name, region, status,
    version_number, published_version, last_published, open_cases, has_draft, submitted
) VALUES
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000001'), 'Fallback — countries without a checklist', 'All roles', 'All roles',
 'Co-operative or producer company', 'All', 'PUBLISHED', 3, 3, '2026-10-02 10:00:00',
 '0 open cases on older versions', FALSE, FALSE),
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000002'), 'India', 'Seller', 'Sellers',
 'Co-operative or producer company', 'All', 'PUBLISHED', 4, 4, '2026-10-09 11:20:00',
 '3 open cases on older versions', FALSE, FALSE),
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000003'), 'India', 'Company', 'Companies',
 'Co-operative or producer company', 'All', 'PUBLISHED', 4, 4, '2026-10-09 11:20:00',
 '2 open cases on older versions', FALSE, FALSE),
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000004'), 'United Arab Emirates', 'Seller', 'Sellers',
 'Co-operative or producer company', 'All', 'PUBLISHED', 2, 2, '2026-10-01 09:05:00',
 '0 open cases on older versions', FALSE, FALSE),
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000005'), 'Saudi Arabia', 'Buyer business', 'Buyers',
 'Co-operative or producer company', 'All', 'WAITING', 2, NULL, NULL,
 'Draft v2 by Sam Okafor', TRUE, TRUE),
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000006'), 'Viet Nam', 'Seller', 'Sellers',
 'Co-operative or producer company', 'All', 'DRAFT', 1, NULL, NULL,
 'Uses fallback', TRUE, FALSE),
 (UUID_TO_BIN('70000000-0000-0000-0000-000000000007'), 'France', 'Buyer business', 'Buyers',
 'Co-operative or producer company', 'All', 'FALLBACK', 0, NULL, NULL,
 'Uses fallback', FALSE, FALSE);

INSERT INTO checklist_documents (id, checklist_id, name, display_order) VALUES
(UUID_TO_BIN('90000000-0000-0000-0000-000000000001'), UUID_TO_BIN('70000000-0000-0000-0000-000000000001'), 'Business registration', 1),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000002'), UUID_TO_BIN('70000000-0000-0000-0000-000000000001'), 'Proof of address', 2),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000003'), UUID_TO_BIN('70000000-0000-0000-0000-000000000002'), 'GST certificate', 1),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000004'), UUID_TO_BIN('70000000-0000-0000-0000-000000000002'), 'PAN card', 2),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000005'), UUID_TO_BIN('70000000-0000-0000-0000-000000000002'), 'Trade licence', 3),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000006'), UUID_TO_BIN('70000000-0000-0000-0000-000000000003'), 'Certificate of incorporation', 1),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000007'), UUID_TO_BIN('70000000-0000-0000-0000-000000000003'), 'GST certificate', 2),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000008'), UUID_TO_BIN('70000000-0000-0000-0000-000000000003'), 'PAN card', 3),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000009'), UUID_TO_BIN('70000000-0000-0000-0000-000000000004'), 'Trade licence', 1),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000010'), UUID_TO_BIN('70000000-0000-0000-0000-000000000004'), 'Emirates ID', 2),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000011'), UUID_TO_BIN('70000000-0000-0000-0000-000000000005'), 'Commercial registration', 1),
(UUID_TO_BIN('90000000-0000-0000-0000-000000000012'), UUID_TO_BIN('70000000-0000-0000-0000-000000000005'), 'VAT certificate', 2);

INSERT INTO draft_documents (id, checklist_id, name, display_order) VALUES
(UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('70000000-0000-0000-0000-000000000005'), 'Commercial registration', 1),
(UUID_TO_BIN('a0000000-0000-0000-0000-000000000002'), UUID_TO_BIN('70000000-0000-0000-0000-000000000005'), 'VAT certificate', 2),
(UUID_TO_BIN('a0000000-0000-0000-0000-000000000003'), UUID_TO_BIN('70000000-0000-0000-0000-000000000006'), 'Business licence', 1);

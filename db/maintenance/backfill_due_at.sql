UPDATE tickets
SET due_at = (created_at AT TIME ZONE current_setting('TimeZone')) +
    CASE priority
        WHEN 'CRITICAL' THEN INTERVAL '1 hour'
        WHEN 'HIGH' THEN INTERVAL '4 hours'
        WHEN 'MEDIUM' THEN INTERVAL '8 hours'
        ELSE INTERVAL '24 hours'
    END
WHERE due_at IS NULL;

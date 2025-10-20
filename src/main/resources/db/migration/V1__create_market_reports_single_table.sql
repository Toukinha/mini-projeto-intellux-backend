CREATE TABLE IF NOT EXISTS market_reports (
  id UUID PRIMARY KEY,
  created_at TIMESTAMP NOT NULL DEFAULT now(),
  type TEXT NOT NULL,
  subject TEXT NOT NULL,
  country TEXT NULL,
  time_frame TEXT NULL,
  language TEXT NULL,
  max_results INT NULL,
  request JSONB NULL,
  result  JSONB NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_market_reports_type_created
  ON market_reports (type, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_market_reports_subject
  ON market_reports (subject);

CREATE INDEX IF NOT EXISTS idx_market_reports_result_gin
  ON market_reports USING GIN (result);

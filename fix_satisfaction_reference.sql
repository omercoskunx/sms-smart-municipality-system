-- Complaint tablosunda Satisfaction referansı olan sütunları temizle, eğer varsa
DO $$ 
BEGIN
  IF EXISTS(SELECT column_name 
            FROM information_schema.columns 
            WHERE table_name = 'complaint' AND column_name = 'satisfaction_id') THEN
    ALTER TABLE complaint DROP COLUMN satisfaction_id;
  END IF;
END $$;

-- Satisfaction tablosunu düşür, eğer varsa
DROP TABLE IF EXISTS satisfaction CASCADE;

-- Satisfaction sequence'i düşür, eğer varsa
DROP SEQUENCE IF EXISTS satisfaction_seq; 
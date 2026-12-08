SET TIME ZONE 'Asia/Jakarta';
CREATE EXTENSION IF NOT EXISTS pgcrypto;

DROP VIEW     IF EXISTS v_laporan_laba_rugi, v_laporan_adj_out, v_kartu_stok, v_transaksi_header, v_stok_barang CASCADE;
DROP TABLE    IF EXISTS transaction_detail_costs, inventory_batches, transaction_details, transactions, products, suppliers, users CASCADE;
DROP SEQUENCE IF EXISTS seq_kode_barang, seq_faktur_out, seq_faktur_in, seq_faktur_adj;
DROP FUNCTION IF EXISTS buat_penjualan(integer, jsonb, integer, text, integer, integer);
DROP FUNCTION IF EXISTS buat_penjualan(integer, jsonb, integer, text, integer);
DROP FUNCTION IF EXISTS expire_pending();
DROP FUNCTION IF EXISTS fn_transaksi_awal();
DROP FUNCTION IF EXISTS fn_transaksi_pencatat_valid();
DROP FUNCTION IF EXISTS fn_transaksi_immutable();
DROP FUNCTION IF EXISTS fn_transaksi_ubah_status();
DROP FUNCTION IF EXISTS fn_detail_sebelum_insert();
DROP FUNCTION IF EXISTS fn_detail_terkunci();

CREATE SEQUENCE seq_kode_barang START 1;
CREATE SEQUENCE seq_faktur_out START 1;
CREATE SEQUENCE seq_faktur_in  START 1;
CREATE SEQUENCE seq_faktur_adj START 1;

CREATE TABLE users (
  id              SERIAL       PRIMARY KEY,
  nama_pengguna   VARCHAR(50)  NOT NULL UNIQUE
                    CHECK (char_length(nama_pengguna) >= 3 AND nama_pengguna = lower(nama_pengguna)),
  kata_sandi_hash TEXT         NOT NULL,
  nama_lengkap    VARCHAR(100) NOT NULL,
  no_telepon      VARCHAR(20)  NOT NULL,
  alamat          TEXT,
  peran           VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER'
                    CHECK (peran IN ('ADMIN', 'MECHANIC', 'CUSTOMER')),
  aktif           BOOLEAN      NOT NULL DEFAULT TRUE,
  dibuat_pada     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE suppliers (
  id            SERIAL       PRIMARY KEY,
  nama_supplier VARCHAR(100) NOT NULL UNIQUE,
  no_telepon    VARCHAR(20)  NOT NULL,
  alamat        TEXT,
  aktif         BOOLEAN      NOT NULL DEFAULT TRUE,
  dibuat_pada   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE products (
  id                 SERIAL       PRIMARY KEY,
  kode_barang        VARCHAR(30)  NOT NULL UNIQUE
                       DEFAULT ('BRG-' || lpad(nextval('seq_kode_barang')::text, 4, '0'))
                       CHECK (kode_barang ~ '^BRG-[0-9]{4,}$'), nama_barang        VARCHAR(100) NOT NULL, jenis_barang       VARCHAR(30)  NOT NULL CHECK (length(trim(jenis_barang)) >= 2 AND length(jenis_barang) <= 30), merk               VARCHAR(50), gambar             VARCHAR(255), harga_beli_default INTEGER      NOT NULL DEFAULT 0 CHECK (harga_beli_default >= 0), harga_jual_default INTEGER      NOT NULL DEFAULT 0 CHECK (harga_jual_default >= 0), stok               INTEGER      NOT NULL DEFAULT 0 CHECK (stok >= 0), stok_minimal       INTEGER      NOT NULL DEFAULT 5 CHECK (stok_minimal >= 0), aktif              BOOLEAN      NOT NULL DEFAULT TRUE, diperbarui_pada    TIMESTAMPTZ  NOT NULL DEFAULT now() ); CREATE INDEX idx_products_jenis ON products (jenis_barang);  CREATE TABLE transactions ( id                        SERIAL       PRIMARY KEY, no_faktur                 VARCHAR(30)  NOT NULL UNIQUE, tipe_transaksi            VARCHAR(10)  NOT NULL CHECK (tipe_transaksi IN ('IN', 'OUT', 'ADJ_IN', 'ADJ_OUT')), status                    VARCHAR(10)  NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED', 'EXPIRED')), id_pelanggan              INTEGER      REFERENCES users (id) ON DELETE RESTRICT, nama_pelanggan            VARCHAR(100), id_supplier               INTEGER      REFERENCES suppliers (id) ON DELETE RESTRICT, dicatat_oleh              INTEGER      NOT NULL REFERENCES users (id) ON DELETE RESTRICT, diselesaikan_oleh         INTEGER      REFERENCES users (id) ON DELETE RESTRICT, metode_bayar              VARCHAR(10)  CHECK (metode_bayar IN ('TUNAI', 'TRANSFER', 'QRIS')), no_referensi              VARCHAR(50), catatan                   TEXT, update_harga_beli_default BOOLEAN      NOT NULL DEFAULT FALSE, dibuat_pada               TIMESTAMPTZ  NOT NULL DEFAULT now(), kedaluwarsa_pada          TIMESTAMPTZ, selesai_pada              TIMESTAMPTZ,    CONSTRAINT ck_supplier               CHECK ((tipe_transaksi = 'IN') = (id_supplier IS NOT NULL)), CONSTRAINT ck_pelanggan_out          CHECK (tipe_transaksi <> 'OUT' OR id_pelanggan IS NOT NULL OR nama_pelanggan IS NOT NULL), CONSTRAINT ck_pelanggan_satu         CHECK (id_pelanggan IS NULL OR nama_pelanggan IS NULL), CONSTRAINT ck_pelanggan_tipe         CHECK (tipe_transaksi = 'OUT' OR (id_pelanggan IS NULL AND nama_pelanggan IS NULL)), CONSTRAINT ck_expired                CHECK (kedaluwarsa_pada IS NULL OR kedaluwarsa_pada > dibuat_pada), CONSTRAINT ck_expired_out            CHECK (tipe_transaksi <> 'OUT' OR kedaluwarsa_pada IS NOT NULL), CONSTRAINT ck_catatan_adj            CHECK (tipe_transaksi NOT IN ('ADJ_IN', 'ADJ_OUT') OR catatan IS NOT NULL), CONSTRAINT ck_bayar                  CHECK (status <> 'COMPLETED' OR tipe_transaksi IN ('ADJ_IN', 'ADJ_OUT') OR metode_bayar IS NOT NULL), CONSTRAINT ck_selesai                CHECK ((status = 'COMPLETED') = (selesai_pada IS NOT NULL)), CONSTRAINT ck_diselesaikan           CHECK (status = 'COMPLETED' OR diselesaikan_oleh IS NULL), CONSTRAINT ck_selesai_setelah_dibuat CHECK (selesai_pada IS NULL OR selesai_pada >= dibuat_pada) ); CREATE INDEX idx_transactions_created   ON transactions (dibuat_pada); CREATE INDEX idx_transactions_completed ON transactions (selesai_pada) WHERE status = 'COMPLETED'; CREATE INDEX idx_transactions_pending   ON transactions (kedaluwarsa_pada) WHERE status = 'PENDING'; CREATE INDEX idx_transactions_customer  ON transactions (id_pelanggan) WHERE id_pelanggan IS NOT NULL; CREATE INDEX idx_transactions_supplier  ON transactions (id_supplier)  WHERE id_supplier IS NOT NULL;  CREATE TABLE transaction_details ( id_transaksi      INTEGER NOT NULL REFERENCES transactions (id) ON DELETE RESTRICT, id_barang         INTEGER NOT NULL REFERENCES products (id)     ON DELETE RESTRICT, jumlah            INTEGER NOT NULL CHECK (jumlah > 0), harga_satuan_real INTEGER NOT NULL CHECK (harga_satuan_real >= 0), harga_modal       INTEGER CHECK (harga_modal >= 0), subtotal          INTEGER GENERATED ALWAYS AS (jumlah * harga_satuan_real) STORED, PRIMARY KEY (id_transaksi, id_barang) ); CREATE INDEX idx_details_product ON transaction_details (id_barang);  CREATE TABLE inventory_batches ( id                  BIGSERIAL PRIMARY KEY, id_barang           INTEGER NOT NULL REFERENCES products (id) ON DELETE RESTRICT, id_transaksi_sumber INTEGER REFERENCES transactions (id) ON DELETE RESTRICT, jumlah_diterima     INTEGER NOT NULL CHECK (jumlah_diterima > 0), jumlah_sisa         INTEGER NOT NULL CHECK (jumlah_sisa >= 0 AND jumlah_sisa <= jumlah_diterima), harga_modal_satuan  INTEGER NOT NULL CHECK (harga_modal_satuan >= 0), dibuat_pada         TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE (id_transaksi_sumber, id_barang) ); CREATE INDEX idx_inventory_batches_fifo ON inventory_batches (id_barang, dibuat_pada, id) WHERE jumlah_sisa > 0; CREATE INDEX idx_inventory_batches_chronology ON inventory_batches (id_barang, dibuat_pada);  CREATE TABLE transaction_detail_costs ( id_transaksi       INTEGER NOT NULL, id_barang          INTEGER NOT NULL, id_batch           BIGINT NOT NULL REFERENCES inventory_batches (id) ON DELETE RESTRICT, jumlah             INTEGER NOT NULL CHECK (jumlah > 0), harga_modal_satuan INTEGER NOT NULL CHECK (harga_modal_satuan >= 0), PRIMARY KEY (id_transaksi, id_barang, id_batch), FOREIGN KEY (id_transaksi, id_barang) REFERENCES transaction_details (id_transaksi, id_barang) ON DELETE RESTRICT ); CREATE INDEX idx_transaction_detail_costs_batch ON transaction_detail_costs (id_batch);  CREATE FUNCTION fn_transaksi_awal() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF NEW.status <> 'PENDING' THEN
    RAISE EXCEPTION 'Transaksi baru harus berstatus PENDING; stok baru berubah saat COMPLETED'
      USING ERRCODE = 'check_violation';
  END IF;

  IF NEW.no_faktur IS NULL THEN
    NEW.no_faktur :=
      (CASE NEW.tipe_transaksi WHEN 'OUT' THEN 'FJ' WHEN 'IN' THEN 'PB' ELSE 'KS' END)
      || '-' || to_char(NEW.dibuat_pada, 'YYMM') || '-'
      || lpad((CASE NEW.tipe_transaksi
                 WHEN 'OUT' THEN nextval('seq_faktur_out')
                 WHEN 'IN'  THEN nextval('seq_faktur_in')
                 ELSE            nextval('seq_faktur_adj')
               END)::text, 4, '0');
  END IF;

  IF NEW.tipe_transaksi = 'OUT' AND NEW.kedaluwarsa_pada IS NULL THEN
    NEW.kedaluwarsa_pada := NEW.dibuat_pada + interval '24 hours';
  END IF;

  RETURN NEW;
END $$;  CREATE TRIGGER trg_transaksi_awal BEFORE INSERT ON transactions FOR EACH ROW EXECUTE FUNCTION fn_transaksi_awal();  CREATE FUNCTION fn_transaksi_pencatat_valid() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
  v_peran             users.peran%TYPE;
  v_aktif             users.aktif%TYPE;
  v_validasi_pencatat BOOLEAN := TRUE;
BEGIN
  IF TG_OP = 'UPDATE' THEN
    v_validasi_pencatat :=
      NEW.dicatat_oleh IS DISTINCT FROM OLD.dicatat_oleh
      OR NEW.tipe_transaksi IS DISTINCT FROM OLD.tipe_transaksi
      OR NEW.id_pelanggan IS DISTINCT FROM OLD.id_pelanggan;
  END IF;

  SELECT peran, aktif INTO v_peran, v_aktif
    FROM users WHERE id = NEW.dicatat_oleh FOR SHARE;
  IF NOT FOUND THEN
    RAISE EXCEPTION 'Pencatat transaksi tidak ditemukan'
      USING ERRCODE = 'foreign_key_violation';
  END IF;
  IF v_validasi_pencatat AND (
    NOT v_aktif OR (
      v_peran NOT IN ('ADMIN', 'MECHANIC')
      AND (v_peran <> 'CUSTOMER' OR NEW.tipe_transaksi <> 'OUT'
           OR NEW.id_pelanggan IS DISTINCT FROM NEW.dicatat_oleh)
    )
  ) THEN
    RAISE EXCEPTION 'Pencatat harus staf aktif atau pelanggan aktif yang membuat pesanan sendiri'
      USING ERRCODE = 'check_violation';
  END IF;
  RETURN NEW;
END $$;  CREATE TRIGGER trg_transaksi_pencatat_valid BEFORE INSERT ON transactions FOR EACH ROW EXECUTE FUNCTION fn_transaksi_pencatat_valid();  CREATE TRIGGER trg_transaksi_pencatat_update_valid BEFORE UPDATE OF dicatat_oleh, tipe_transaksi, id_pelanggan, diselesaikan_oleh ON transactions FOR EACH ROW EXECUTE FUNCTION fn_transaksi_pencatat_valid();  CREATE FUNCTION fn_transaksi_immutable() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF OLD.status <> 'PENDING' THEN
    RAISE EXCEPTION 'Transaksi berstatus % tidak dapat diubah', OLD.status
      USING ERRCODE = 'check_violation';
  END IF;
  IF NEW.tipe_transaksi IS DISTINCT FROM OLD.tipe_transaksi THEN
    RAISE EXCEPTION 'Tipe transaksi tidak dapat diubah setelah dibuat'
      USING ERRCODE = 'check_violation';
  END IF;
  RETURN NEW;
END $$;  CREATE TRIGGER trg_transaksi_immutable BEFORE UPDATE ON transactions FOR EACH ROW EXECUTE FUNCTION fn_transaksi_immutable();  CREATE FUNCTION fn_detail_sebelum_insert() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
  v_tipe     transactions.tipe_transaksi%TYPE;
  v_status   transactions.status%TYPE;
  v_peran    users.peran%TYPE;
  v_p        products%ROWTYPE;
  v_tertahan BIGINT;
BEGIN
  SELECT t.tipe_transaksi, t.status, u.peran INTO v_tipe, v_status, v_peran
    FROM transactions t
    JOIN users u ON u.id = t.dicatat_oleh
   WHERE t.id = NEW.id_transaksi
   FOR SHARE OF t;
  IF NOT FOUND THEN
    RAISE EXCEPTION 'Transaksi % tidak ditemukan', NEW.id_transaksi
      USING ERRCODE = 'foreign_key_violation';
  END IF;
  IF v_status <> 'PENDING' THEN
    RAISE EXCEPTION 'Barang hanya bisa ditambahkan ke transaksi PENDING (status sekarang: %)', v_status
      USING ERRCODE = 'check_violation';
  END IF;

  SELECT * INTO v_p FROM products WHERE id = NEW.id_barang FOR UPDATE;
  IF NOT FOUND THEN
    RAISE EXCEPTION 'Barang dengan id % tidak ditemukan', NEW.id_barang
      USING ERRCODE = 'foreign_key_violation';
  END IF;
  IF NOT v_p.aktif THEN
    RAISE EXCEPTION '
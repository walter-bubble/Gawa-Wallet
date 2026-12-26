CREATE TABLE app_users(
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
full_name VARCHAR(120) NOT NULL,
email_address VARCHAR(150) NOT NULL UNIQUE,
phone_number VARCHAR(20) NOT NULL UNIQUE,
password_hash VARCHAR(255) NOT NULL,
role VARCHAR(30) NOT NULL DEFAULT 'USER',
is_active BOOLEAN NOT NULL DEFAULT TRUE,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW());

CREATE INDEX idx_app_users_email_address ON app_users(email_address);
CREATE INDEX idx_app_users_email_address ON app_users(phone_number);

CREATE TABLE wallets(
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
user_id UUID NOT NULL UNIQUE,
currency VARCHAR(3) NOT NULL DEFAULT 'KES',
total_balance NUMERIC(19,2) NOT NULL DEFAULT 0.00,
unallocated_balance NUMERIC (19,2) NOT NULL DEFAULT 0.00,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW()


CONSTRAINTS fk_wallets_user FOREIGN KEY (user_id) REFERENCES app_users(id) ON DELETE CASCADE,
CONSTRAINTS chk_wallet_total_non_negative CHECK (total_balance>=0),
CONSTRAINTS chk_wallets_unallocated_non_negative CHECK(unallocated_balance>=0));

CREATE INDEX idx_wallets_user_id ON wallets(user_id);

CREATE TABLE expense_buckets(
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
wallet_id UUID NOT NULL,
bucket_name VARCHAR(100) NOT NULL,
category VARCHAR(50)NOT NULL,
allocation_mode VARCHAR(20) NOT NULL,
allocation_value NUMERIC(19,2)NOT NULL,
target_amount(19,2),
current_balance NUMERIC(19,2)NOT NULL DEFAULT 0.00,
priority INTEGER NOT NULL,
reset_policy VARCHAR(20) NOT NULL DEFAULT 'MONTHLY_SWEEP',
is_locked BOOLEAN NOT NULL DEFAULT FALSE,
is_active BOOLEAN NOT NULL DEFAULT TRUE,
created_at TIMESTAMP NOT NULL DEFAULT NOW(),
updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

 CONSTRAINT fk_buckets_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE,
 CONSTRAINT chk_bucket_balance_non_negative CHECK (current_balance>=0),
 CONSTRAINT chk_allocation_value_positive CHECK (allocation_value>=o),
 CONSTRAINT uq_wallet_bucket_name UNIQUE (wallet_id,name));

 CREATE INDEX idx_buckets_wallet_priority ON expense_buckets(wallet_id,priority) WHERE is_active = TRUE;

 CREATE TABLE deposit_transactions(
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wallet_id UUID NOT NULL,
    external_ref VARCHAR (100) NOT NULL UNIQUE,
    source VARCHAR (50) NOT NULL DEFAULT 'MPESA',
    amount NUMERIC(19,2) NOT NULL,
    status VARCHAR(20)NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_deposit_wallet FOREIGN KEY (wallet_id)REFERENCES wallets(id)),
    CONSTRAINT chk_deposit_amount_positive CHECK(amount>0)
 );

 CREATE TABLE ledger_entries(
   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     transaction_ref VARCHAR(100) NOT NULL,
     wallet_id UUID NOT NULL,
     bucket_id UUID,
     entry_type VARCHAR(20) NOT NULL,
     direction VARCHAR(10) NOT NULL,
     amount NUMERIC(19, 4) NOT NULL,
     balance_after NUMERIC(19, 4) NOT NULL,
     description VARCHAR(255),
     created_at TIMESTAMP NOT NULL DEFAULT NOW(),

     CONSTRAINT fk_ledger_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id),
     CONSTRAINT fk_ledger_bucket FOREIGN KEY (bucket_id) REFERENCES expense_buckets(id),
     CONSTRAINT chk_ledger_amount_positive CHECK (amount > 0)
 );
CREATE INDEX idx_ledger_wallet_created ON ledger_entries(wallet_id, created_at DESC);
CREATE INDEX idx_ledger_transaction_ref ON ledger_entries(transaction_ref);
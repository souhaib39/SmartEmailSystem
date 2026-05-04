-- Create Databases
CREATE DATABASE n8n;
CREATE DATABASE smartmail;

-- Create Users
CREATE USER n8n WITH PASSWORD 'n8npassword';
CREATE USER smartmail WITH PASSWORD 'smartmailpassword';

-- Grant DB privileges
GRANT ALL PRIVILEGES ON DATABASE n8n TO n8n;
GRANT ALL PRIVILEGES ON DATABASE smartmail TO smartmail;

-------------------------------------------------
-- Configure smartmail database
-------------------------------------------------
\c smartmail;

ALTER SCHEMA public OWNER TO smartmail;
GRANT ALL PRIVILEGES ON SCHEMA public TO smartmail;

-------------------------------------------------
-- Configure n8n database
-------------------------------------------------
\c n8n;

ALTER SCHEMA public OWNER TO n8n;
GRANT ALL PRIVILEGES ON SCHEMA public TO n8n;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL ON TABLES TO smartmail;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL ON SEQUENCES TO smartmail;
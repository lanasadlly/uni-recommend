CREATE TYPE
	member_role
AS
	ENUM
(
	'ORD',
	'ADMIN'
);

CREATE TABLE IF NOT EXISTS
	members
(
	id BIGINT
		GENERATED ALWAYS AS IDENTITY,
	login VARCHAR (255)
		NOT NULL,
	password VARCHAR (255)
		NOT NULL,
	role MEMBER_ROLE
		NOT NULL
		DEFAULT 'ORD',

	CONSTRAINT
		pk_id
	PRIMARY KEY
		(id),

	CONSTRAINT
		un_login
	UNIQUE
		(login)
);
CREATE TABLE Tasks (
    id SERIAL PRIMARY KEY,
    creatorId INT NOT NULL,
    assignedUserId INT,
    status VARCHAR(20) CHECK ( status IN ('DONE', 'IN PROGRESS', 'CREATED') ) DEFAULT 'CREATED',
    createDateTime TIMESTAMP NOT NULL,
    deadline TIMESTAMP,
    priority VARCHAR(20) CHECK ( priority in ('LOW', 'MEDIUM', 'HIGH') )
)
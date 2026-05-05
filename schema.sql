-- Vehicle Identification System -- schema + seed data

DROP TABLE IF EXISTS violation, police_report, insurance, customer_query,
                     service_record, vehicle, customer, app_user CASCADE;

CREATE TABLE customer (
  customer_id SERIAL PRIMARY KEY,
  name        VARCHAR(120) NOT NULL,
  address     VARCHAR(255),
  phone       VARCHAR(40),
  email       VARCHAR(120)
);

CREATE TABLE vehicle (
  vehicle_id          SERIAL PRIMARY KEY,
  registration_number VARCHAR(40) UNIQUE NOT NULL,
  make                VARCHAR(60),
  model               VARCHAR(60),
  year                INT,
  owner_id            INT REFERENCES customer(customer_id) ON DELETE SET NULL
);

CREATE TABLE service_record (
  service_id   SERIAL PRIMARY KEY,
  vehicle_id   INT REFERENCES vehicle(vehicle_id) ON DELETE CASCADE,
  service_date DATE NOT NULL,
  service_type VARCHAR(80),
  description  TEXT,
  cost         NUMERIC(10,2)
);

CREATE TABLE customer_query (
  query_id      SERIAL PRIMARY KEY,
  customer_id   INT REFERENCES customer(customer_id) ON DELETE CASCADE,
  vehicle_id    INT REFERENCES vehicle(vehicle_id)  ON DELETE CASCADE,
  query_date    DATE NOT NULL,
  query_text    TEXT,
  response_text TEXT
);

CREATE TABLE police_report (
  report_id    SERIAL PRIMARY KEY,
  vehicle_id   INT REFERENCES vehicle(vehicle_id) ON DELETE CASCADE,
  report_date  DATE NOT NULL,
  report_type  VARCHAR(40),
  description  TEXT,
  officer_name VARCHAR(120)
);

CREATE TABLE violation (
  violation_id   SERIAL PRIMARY KEY,
  vehicle_id     INT REFERENCES vehicle(vehicle_id) ON DELETE CASCADE,
  violation_date DATE NOT NULL,
  violation_type VARCHAR(80),
  fine_amount    NUMERIC(10,2),
  status         VARCHAR(20) DEFAULT 'Unpaid'
);

CREATE TABLE insurance (
  insurance_id  SERIAL PRIMARY KEY,
  vehicle_id    INT REFERENCES vehicle(vehicle_id) ON DELETE CASCADE,
  provider      VARCHAR(120),
  policy_number VARCHAR(80) UNIQUE,
  start_date    DATE,
  end_date      DATE,
  premium       NUMERIC(10,2)
);

CREATE TABLE app_user (
  user_id   VARCHAR(40) PRIMARY KEY,
  password  VARCHAR(120) NOT NULL,
  role      VARCHAR(20)  NOT NULL,
  full_name VARCHAR(120),
  active    BOOLEAN DEFAULT TRUE
);

-- ------- seed data -------
INSERT INTO app_user (user_id, password, role, full_name) VALUES
 ('admin',      'admin', 'ADMIN',     'System Administrator'),
 ('workshop1',  'pass',  'WORKSHOP',  'Workshop Operator'),
 ('customer1',  'pass',  'CUSTOMER',  'Owner Portal'),
 ('police1',    'pass',  'POLICE',    'Police Officer'),
 ('insurance1', 'pass',  'INSURANCE', 'Insurance Agent');

INSERT INTO customer (name, address, phone, email) VALUES
 ('Alice Johnson', '12 Oak St',     '555-1010', 'alice@example.com'),
 ('Bob Smith',     '88 Pine Ave',   '555-1020', 'bob@example.com'),
 ('Carla Diaz',    '5 Maple Rd',    '555-1030', 'carla@example.com'),
 ('David Lee',     '77 Birch Blvd', '555-1040', 'david@example.com'),
 ('Eva Brown',     '4 Cedar Ln',    '555-1050', 'eva@example.com');

INSERT INTO vehicle (registration_number, make, model, year, owner_id) VALUES
 ('REG-001', 'Toyota',    'Corolla',  2018, 1),
 ('REG-002', 'Honda',     'Civic',    2020, 2),
 ('REG-003', 'Ford',      'Focus',    2017, 3),
 ('REG-004', 'BMW',       '320i',     2021, 4),
 ('REG-005', 'Tesla',     'Model 3',  2022, 5),
 ('REG-006', 'Hyundai',   'Elantra',  2019, 1),
 ('REG-007', 'Mazda',     'CX-5',     2020, 2),
 ('REG-008', 'Nissan',    'Altima',   2016, 3),
 ('REG-009', 'Chevrolet', 'Malibu',   2018, 4),
 ('REG-010', 'Kia',       'Sportage', 2023, 5),
 ('REG-011', 'VW',        'Golf',     2015, 1),
 ('REG-012', 'Audi',      'A4',       2019, 2),
 ('REG-013', 'Subaru',    'Outback',  2020, 3),
 ('REG-014', 'Lexus',     'IS 300',   2021, 4),
 ('REG-015', 'Jeep',      'Wrangler', 2017, 5),
 ('REG-016', 'Ram',       '1500',     2022, 1),
 ('REG-017', 'GMC',       'Sierra',   2018, 2),
 ('REG-018', 'Dodge',     'Charger',  2019, 3),
 ('REG-019', 'Acura',     'TLX',      2020, 4),
 ('REG-020', 'Volvo',     'XC60',     2021, 5),
 ('REG-021', 'Porsche',   'Macan',    2022, 1),
 ('REG-022', 'Mini',      'Cooper',   2018, 2);

INSERT INTO service_record (vehicle_id, service_date, service_type, description, cost) VALUES
 (1, '2024-02-12', 'Oil Change',    'Synthetic oil + filter',   75.00),
 (2, '2024-03-04', 'Brake Service', 'Front pads replaced',     220.00),
 (3, '2024-05-19', 'Tire Rotation', '4-wheel rotation',         40.00),
 (4, '2024-06-21', 'Battery',       '12V battery replacement', 180.00),
 (5, '2024-07-02', 'Inspection',    'Annual safety check',      60.00);

INSERT INTO customer_query (customer_id, vehicle_id, query_date, query_text, response_text) VALUES
 (1, 1, '2024-04-01', 'When is my next service due?',     'In 2 months.'),
 (2, 2, '2024-05-15', 'Are my brakes still under warranty?', 'Yes, until 2025.'),
 (3, 3, '2024-06-10', 'How do I report an accident?',      'Use the police module.');

INSERT INTO police_report (vehicle_id, report_date, report_type, description, officer_name) VALUES
 (3, '2024-04-22', 'Accident', 'Minor fender bender at 5th & Main', 'Officer Garcia'),
 (8, '2024-05-30', 'Theft',    'Vehicle reported stolen overnight', 'Officer Patel');

INSERT INTO violation (vehicle_id, violation_date, violation_type, fine_amount, status) VALUES
 (1, '2024-03-12', 'Speeding',         120.00, 'Paid'),
 (4, '2024-04-09', 'Illegal Parking',   60.00, 'Unpaid'),
 (7, '2024-05-20', 'Red Light',        200.00, 'Unpaid');

INSERT INTO insurance (vehicle_id, provider, policy_number, start_date, end_date, premium) VALUES
 (1, 'Acme Insurance', 'POL-1001', '2024-01-01', '2025-01-01', 850.00),
 (2, 'BlueShield Auto','POL-1002', '2024-02-15', '2025-02-15', 920.00),
 (3, 'Acme Insurance', 'POL-1003', '2024-03-01', '2025-03-01', 700.00),
 (4, 'SafeDrive',      'POL-1004', '2024-04-10', '2025-04-10', 1100.00),
 (5, 'BlueShield Auto','POL-1005', '2024-05-05', '2025-05-05', 1300.00);

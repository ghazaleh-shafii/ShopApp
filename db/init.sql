CREATE TABLE products (
                          id NUMBER PRIMARY KEY,
                          name NVARCHAR2(30),
                          brand NVARCHAR2(30),
                          price NUMBER
);

CREATE SEQUENCE product_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE customers (
                           id NUMBER PRIMARY KEY,
                           name NVARCHAR2(50),
                           family NVARCHAR2(50),
                           phone NVARCHAR2(30),
                           email NVARCHAR2(100)
);

CREATE SEQUENCE customer_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE sells (
                       id NUMBER PRIMARY KEY,
                       customer_id NUMBER REFERENCES customers(id),
                       product_id NUMBER REFERENCES products(id),
                       quantity NUMBER,
                       total_price NUMBER,
                       sell_date DATE
);

CREATE SEQUENCE sell_seq START WITH 1 INCREMENT BY 1;
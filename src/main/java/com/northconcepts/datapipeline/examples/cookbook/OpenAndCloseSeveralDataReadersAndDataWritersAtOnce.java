package com.northconcepts.datapipeline.examples.cookbook;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import com.northconcepts.datapipeline.core.DataEndpointGroup;
import com.northconcepts.datapipeline.core.DataReader;
import com.northconcepts.datapipeline.core.DataWriter;
import com.northconcepts.datapipeline.core.Record;
import com.northconcepts.datapipeline.csv.CSVReader;
import com.northconcepts.datapipeline.jdbc.JdbcWriter;

public class OpenAndCloseSeveralDataReadersAndDataWritersAtOnce {
    
    public static void main(String[] args) throws Throwable {
        // connect to the database
        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:dp-cookbook", "sa", "");
        createTable(connection);

        DataReader reader = new CSVReader(new File("example/data/input/credit-balance-01.csv"))
            .setFieldNamesInFirstRow(true);
        
        DataWriter writer = new  JdbcWriter(connection, "dp_credit_balance")
            .setAutoCloseConnection(true)
            .setBatchSize(100);
        
        DataEndpointGroup group = new DataEndpointGroup()
            .add(reader)
            .add(writer);

        group.open();
        try {
            Record record;
            while ((record = reader.read()) != null) {
                writer.write(record);
            }
        } finally {
            group.close();
        }
    }

    private static void createTable(Connection connection) throws Throwable {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE dp_credit_balance ("
                + "Account INTEGER, "
                + "LastName VARCHAR(256), "
                + "FirstName VARCHAR(256), "
                + "Balance DOUBLE, "
                + "CreditLimit DOUBLE, "
                + "AccountCreated VARCHAR(16), "
                + "Rating CHAR(1))");
        }
    }

}

package com.northconcepts.datapipeline.examples.cookbook.advanced;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import com.northconcepts.datapipeline.core.DataReader;
import com.northconcepts.datapipeline.core.DataWriter;
import com.northconcepts.datapipeline.core.FieldList;
import com.northconcepts.datapipeline.core.RemoveDuplicatesReader;
import com.northconcepts.datapipeline.csv.CSVReader;
import com.northconcepts.datapipeline.jdbc.JdbcWriter;
import com.northconcepts.datapipeline.job.Job;
import com.northconcepts.datapipeline.transform.RemoveFields;
import com.northconcepts.datapipeline.transform.SetCalculatedField;
import com.northconcepts.datapipeline.transform.TransformingReader;

public class WriteACsvFileToDatabaseWithTransformation {
    
    public static void main(String[] args) throws Throwable {
        DataReader reader = new CSVReader(new File("example/data/input/credit-balance-01.csv"))
            .setFieldNamesInFirstRow(true);
        
        // Use only the "Rating" and "CreditLimit" fields in duplicate test
        reader = new RemoveDuplicatesReader(reader, new FieldList("Rating", "CreditLimit"));        
        
        // Add AvailableCredit field, remove "CreditLimit", "Balance" fields
        reader = new TransformingReader(reader)
            .add(new SetCalculatedField("AvailableCredit", "parseDouble(CreditLimit) - parseDouble(Balance)"))
            .add(new RemoveFields("CreditLimit", "Balance"));
        
        DataWriter writer = new  JdbcWriter(getJdbcConnection(), "dp_credit_balance")
            .setAutoCloseConnection(true)
            .setBatchSize(100);
        
        Job.run(reader, writer);
    }
    
    private static Connection getJdbcConnection() throws Throwable {
        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:dp-cookbook", "sa", "");
        createTable(connection);
        return connection;
    }

    private static void createTable(Connection connection) throws Throwable {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE dp_credit_balance ("
                + "Account INTEGER, "
                + "LastName VARCHAR(256), "
                + "FirstName VARCHAR(256), "
                + "AccountCreated VARCHAR(16), "
                + "Rating CHAR(1), "
                + "AvailableCredit DOUBLE)");
        }
    }

}

package com.northconcepts.datapipeline.examples.cookbook;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import com.northconcepts.datapipeline.core.DataEndpoint;
import com.northconcepts.datapipeline.core.DataReader;
import com.northconcepts.datapipeline.core.DataWriter;
import com.northconcepts.datapipeline.jdbc.JdbcWriter;
import com.northconcepts.datapipeline.job.Job;
import com.northconcepts.datapipeline.transform.BasicFieldTransformer;
import com.northconcepts.datapipeline.transform.TransformingReader;
import com.northconcepts.datapipeline.xml.XmlReader;
import com.northconcepts.datapipeline.logger.Logger;

public class ReadAnXmlFile2 {
    
    public static final Logger log = DataEndpoint.log;

    public static void main(String[] args) throws Throwable {
        // connect to the database
        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:dp-cookbook", "sa", "");
        createTable(connection);

        String inputFile = "example/data/input/bookstore.xml";
        String targetTable = "book";
        
        DataReader reader = new XmlReader(new File(inputFile))
        	.addField("title", "//book/title/text()")
        	.addField("language", "//book/title/@lang")
        	.addField("price", "//book/price/text()")
        	.addRecordBreak("//book");
        
        reader = new TransformingReader(reader)
            .add(new BasicFieldTransformer("price")
                .nullToValue("0")
                .replaceString("$", "")
                .trim()
                .stringToDouble());

        DataWriter writer = new  JdbcWriter(connection, targetTable)
            .setAutoCloseConnection(true)
            .setBatchSize(100);
   
        Job.run(reader, writer);
    }

    private static void createTable(Connection connection) throws Throwable {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE book ("
                + "title VARCHAR(256), "
                + "language VARCHAR(16), "
                + "price DOUBLE)");
        }
    }

}

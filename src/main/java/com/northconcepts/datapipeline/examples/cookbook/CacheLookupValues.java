package com.northconcepts.datapipeline.examples.cookbook;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import com.northconcepts.datapipeline.core.DataReader;
import com.northconcepts.datapipeline.core.FieldList;
import com.northconcepts.datapipeline.core.StreamWriter;
import com.northconcepts.datapipeline.csv.CSVReader;
import com.northconcepts.datapipeline.job.Job;
import com.northconcepts.datapipeline.transform.TransformingReader;
import com.northconcepts.datapipeline.transform.lookup.CachedLookup;
import com.northconcepts.datapipeline.transform.lookup.JdbcLookup;
import com.northconcepts.datapipeline.transform.lookup.Lookup;
import com.northconcepts.datapipeline.transform.lookup.LookupTransformer;

public class CacheLookupValues {
    
    public static void main(String[] args) throws Throwable {
        // connect to the database
        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:dp-cookbook", "sa", "");
        createTable(connection);

        DataReader reader = new CSVReader(new File("example/data/input/credit-balance-01.csv"))
            .setFieldNamesInFirstRow(true);
        

        /* This lookup matches 
         *    [example/data/input/credit-balance-01.csv].[Rating] to [dp_rating].[rating_code]
         * to return    
         *    [dp_rating].[rating_description]
         */ 
        Lookup lookup = new JdbcLookup(connection, 
                "SELECT rating_description FROM dp_rating WHERE rating_code=?");
        
        // cache JdbcLookup        
        lookup = new CachedLookup(lookup);   

        reader = new TransformingReader(reader)
                .add(new LookupTransformer(new FieldList("Rating"), lookup));
        
        Job.run(reader, new StreamWriter(System.out));
        
        connection.close();
    }

    private static void createTable(Connection connection) throws Throwable {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE dp_rating ("
                + "rating_code CHAR(1), "
                + "rating_description VARCHAR(256))");
            statement.execute("INSERT INTO dp_rating VALUES ('A', 'Excellent')");
            statement.execute("INSERT INTO dp_rating VALUES ('B', 'Good')");
            statement.execute("INSERT INTO dp_rating VALUES ('C', 'Fair')");
        }
    }

}

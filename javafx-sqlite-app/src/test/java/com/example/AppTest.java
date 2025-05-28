package com.example;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class AppTest 
{
    private DatabaseManager dbManager;
    
    @Before
    public void setUp() {
        dbManager = new DatabaseManager();
    }
    
    @After
    public void tearDown() {
        if (dbManager != null) {
            dbManager.closeConnection();
        }
    }

    @Test
    public void testDatabaseConnection()
    {
        assertNotNull("Database manager should not be null", dbManager);
    }
    
    @Test
    public void testCreateTable()
    {
        try {
            dbManager.createTables();
            assertTrue(true);
        } catch (Exception e) {
            assertTrue("Table creation should not throw an exception: " + e.getMessage(), false);
        }
    }
    
    @Test
    public void shouldAnswerWithTrue()
    {
        assertTrue(true);
    }
}

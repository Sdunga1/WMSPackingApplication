package com.packing;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

public class Application {
    public static void main(String[] args) {
        try {
            Tomcat tomcat = new Tomcat();
            tomcat.setPort(8080);
            tomcat.setHostname("localhost");
            tomcat.getConnector();

            String webappDirLocation = new File("src/main/webapp").getAbsolutePath();
            Context ctx = tomcat.addWebapp("", webappDirLocation);
            
            // Add classes to classpath
            File additionWebInfClasses = new File("target/classes");
            StandardRoot resources = new StandardRoot(ctx);
            resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                    additionWebInfClasses.getAbsolutePath(), "/"));
            ctx.setResources(resources);

            tomcat.start();
            System.out.println("=========================================");
            System.out.println("Backend server started on http://localhost:8080");
            System.out.println("API endpoints available at http://localhost:8080/api");
            System.out.println("=========================================");
            tomcat.getServer().await();
        } catch (Exception e) {
            System.err.println("Error starting server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}


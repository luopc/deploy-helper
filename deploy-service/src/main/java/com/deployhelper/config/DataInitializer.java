package com.deployhelper.config;

import com.deployhelper.entity.TaskDefinition;
import com.deployhelper.repository.TaskDefinitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private TaskDefinitionRepository taskDefinitionRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize sample task definitions
        if (taskDefinitionRepository.count() == 0) {
            createSampleTaskDefinitions();
        }
    }
    
    private void createSampleTaskDefinitions() {
        // Valuation Service Deploy Task
        TaskDefinition valuationDeploy = new TaskDefinition();
        valuationDeploy.setTaskName("valuation-service-deploy");
        valuationDeploy.setDescription("Deploy valuation service with specific version and parameters");
        valuationDeploy.setCommandTemplate("java -jar valuation-service-{version}.jar {parameters}");
        valuationDeploy.setDefaultTimeoutMinutes(30);
        valuationDeploy.setFailureStrategy(TaskDefinition.FailureStrategy.RETRY);
        taskDefinitionRepository.save(valuationDeploy);
        
        // Risk Service Deploy Task
        TaskDefinition riskDeploy = new TaskDefinition();
        riskDeploy.setTaskName("risk-service-deploy");
        riskDeploy.setDescription("Deploy risk management service");
        riskDeploy.setCommandTemplate("java -jar risk-service-{version}.jar {parameters}");
        riskDeploy.setDefaultTimeoutMinutes(25);
        riskDeploy.setFailureStrategy(TaskDefinition.FailureStrategy.CANCEL);
        taskDefinitionRepository.save(riskDeploy);
        
        // Database Migration Task
        TaskDefinition dbMigration = new TaskDefinition();
        dbMigration.setTaskName("database-migration");
        dbMigration.setDescription("Run database migration scripts");
        dbMigration.setCommandTemplate("liquibase update --url=jdbc:mysql://localhost:3306/db --changeLogFile=changelog-{version}.xml {parameters}");
        dbMigration.setDefaultTimeoutMinutes(15);
        dbMigration.setFailureStrategy(TaskDefinition.FailureStrategy.CANCEL);
        taskDefinitionRepository.save(dbMigration);
        
        // Stress Test Task
        TaskDefinition stressTest = new TaskDefinition();
        stressTest.setTaskName("stress-test");
        stressTest.setDescription("Execute stress testing suite");
        stressTest.setCommandTemplate("java -cp stress-test-{version}.jar StressTestRunner {parameters}");
        stressTest.setDefaultTimeoutMinutes(60);
        stressTest.setFailureStrategy(TaskDefinition.FailureStrategy.RETRY);
        taskDefinitionRepository.save(stressTest);
    }
}
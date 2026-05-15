
package com.ds.app;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ds.app.entity.Designation;
import com.ds.app.repository.DesignationRepository;



@Component

public class DesignationSeeder implements CommandLineRunner {

    @Autowired
    private DesignationRepository desigRepo;
    
    @Override
    public void run(String... args) {
    	
    	if(desigRepo.count()>0) {
    		System.out.println("Skipping designation seeding");
    		return ;
    	}
    	
    	desigRepo.saveAll(List.of(
    	create("Junior developer", 1),
    	create("Senior developer", 2),
    	create("Associate", 3),
    	create("Director",4)
    	));
    	System.out.println(" Leave types seeded");
    	

    	     

    }
	public Designation create( String designationName,Integer Level) {
		Designation d= new Designation();
		d.setDesignationName(designationName);
		d.setLevel(Level);
		return desigRepo.save(d);
	}
    	
    	
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    


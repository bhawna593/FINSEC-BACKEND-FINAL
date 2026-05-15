package com.ds.app;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ds.app.entity.LeaveType;
import com.ds.app.repository.LeaveTypeRepository;

@Component

public class LeaveTypeSeeder implements CommandLineRunner {

    @Autowired
    private LeaveTypeRepository leaveTypeRepo;
    
    @Override
    public void run(String... args) {
    	
    	if(leaveTypeRepo.count()>0) {
    		System.out.println("Skipping leave seeding");
    		return ;
    	}
    	
    	leaveTypeRepo.saveAll(List.of(
    	create("Casual Leave", 10, false,LocalDate.of(2026, 12, 31)),
    	create("Earned Leave", 5, false,LocalDate.of(2026, 12, 31)),
    	create("Discretionary Leave", 8, false,LocalDate.of(2026, 12, 31)),
    	create("Leave without Pay",5,true,LocalDate.of(2026,12,31))
    	));
    	System.out.println(" Leave types seeded");
    	

    	     

    }
	public LeaveType create( String name, Integer quota, Boolean unpaid, LocalDate validTill) {
		LeaveType leave=new LeaveType();
		leave.setName(name);
		leave.setYearlyQuota(quota);
		leave.setUnpaid(unpaid);
		leave.setValidTill(validTill);
		return leave;
	}
    	
    	
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    


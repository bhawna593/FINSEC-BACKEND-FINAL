

package com.ds.app.enums;

//Used on LeaveRequest.status
//Default when employee applies = PENDING
//Manager sets APPROVED or REJECTED
//Employee can CANCELLED their own pending request
public enum LeaveStatus {
 PENDING,
 APPROVED,
 REJECTED,
 CANCELLED
}

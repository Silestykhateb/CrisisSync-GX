USE crisissync_proto;

DELETE FROM Equipment WHERE equipment_id IN (101, 102, 103, 104, 105);

INSERT INTO Equipment VALUES
                          (101, 'Ambulance', 'Available', 1, 420, NOW(), 1),
                          (102, 'FireTruck', 'Available', 1, 890, NOW(), 1),
                          (103, 'Bulldozer', 'OutOfService', 2, 1540, NOW(), 1),
                          (104, 'DecontaminationTent', 'Available', 3, 110, NOW(), 1),
                          (105, 'Generator', 'Reserved', 2, 630, NOW(), 1);
## High-level Architecture

![High-Level Architecture](docs/architecture.svg)

## EER Diagram for Database

![EER Diagram](docs/eer-diagram.png)

```mermaid
sequenceDiagram
    actor Client as API Client
    participant C as CourierController
    participant S as CourierServiceImpl
    participant D as DistanceCalculationService
    participant R as Persistence Layer
    participant DB as MySQL
    participant E as Event Publisher
    participant L as Proximity Listener
    participant V as StoreVisitationServiceImpl
    participant Log as StoreVisitationLogging

    Client->>C: POST /api/couriers/courier-locations
    C->>C: Validate request

    alt Invalid request
        C-->>Client: 400 Bad Request
    else Valid request
        C->>S: processCourier(geolocation)
        Note over S,DB: Transaction begins

        S->>R: findByIdForUpdate(courierId)
        R->>DB: SELECT ... FOR UPDATE
        DB-->>R: Courier
        R-->>S: Courier

        alt Courier not found
            Note over S,DB: Transaction rollback
            S-->>C: ResourceNotFoundException
            C-->>Client: 404 Not Found
        else Courier exists
            S->>R: Check duplicate location
            R->>DB: Check courier ID and timestamp
            DB-->>R: Result
            R-->>S: exists

            alt Duplicate location
                Note over S: Skip location processing
            else New location
                alt First location
                    S->>S: Initialize latest position
                else In-order location
                    S->>D: Calculate distance
                    D->>D: Haversine strategy
                    D-->>S: Distance
                    S->>S: Update total distance and latest position
                else Out-of-order location
                    S->>R: Find previous and next locations
                    R->>DB: Query adjacent locations
                    DB-->>R: Adjacent locations
                    R-->>S: Previous and next
                    S->>D: Calculate affected distances
                    D-->>S: Distances
                    S->>S: Correct total distance
                end

                S->>R: Save courier location
                S->>E: Publish CourierProximityEvent

                Note over S,V: Before transaction commit
                E->>L: Notify proximity listener
                L->>V: checkStoreProximity(event)
                V->>R: Find stores and previous location
                R->>DB: Query stores and location history
                DB-->>R: Results
                R-->>V: Stores and previous location

                loop For each store
                    V->>D: Calculate proximity
                    D-->>V: Distance in meters

                    opt Inside radius and previous position outside
                        V->>R: Find last accepted visit
                        R->>DB: Query visit history
                        DB-->>R: Last visit
                        R-->>V: Last visit

                        opt No previous visit or at least 60 seconds elapsed
                            V->>R: Save store visitation
                            V->>E: Publish StoreVisitationEvent
                        end
                    end
                end
                V-->>L: Complete
            end

            Note over R,DB: Flush pending JPA changes
            R->>DB: Persist pending changes
            Note over S,DB: Commit transaction and release lock

            opt Store visitation event published
                E->>Log: AFTER_COMMIT notification
                Log->>Log: Log store entrance
            end

            S-->>C: Complete
            C-->>Client: 204 No Content
        end
    end
```
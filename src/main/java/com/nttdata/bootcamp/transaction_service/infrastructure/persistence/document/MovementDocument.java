package com.nttdata.bootcamp.transaction_service.infrastructure.persistence.document;

import com.nttdata.bootcamp.transaction_service.domain.model.MovementType;
import com.nttdata.bootcamp.transaction_service.domain.model.ProductType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * MongoDB document representation for the 'movements' collection within the reactive persistence layer.
 * <p>
 * Technical & Business Rules:
 * - Maps database records directly to the 'movements' collection in MongoDB (transaction_db).
 * - Enforces indexing on the 'product_id' field for fast queries.
 * </p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "movements")
public class MovementDocument {

    @Id
    private String id;

    @Indexed
    @Field("product_id")
    private String productId;

    @Field("product_type")
    private ProductType productType;

    @Field("movement_type")
    private MovementType movementType;

    @Field("amount")
    private Double amount;

    @Field("created_at")
    private LocalDateTime createdAt;
}

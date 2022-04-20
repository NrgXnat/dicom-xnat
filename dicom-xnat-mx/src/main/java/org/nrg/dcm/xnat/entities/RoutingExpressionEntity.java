package org.nrg.dcm.xnat.entities;

import org.nrg.framework.orm.hibernate.AbstractHibernateEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"expression"}))
public class RoutingExpressionEntity extends AbstractHibernateEntity {
    @Nullable private String description;
    @Nonnull private String expression;
    @Nonnull private String routingType;

    @Column(nullable = true)
    public String getDescription() {
        return description;
    }

    public void setDescription(@Nonnull String description) {
        this.description = description;
    }

    @Nonnull
    @Column(nullable = false)
    public String getExpression() {
        return expression;
    }

    public void setExpression(@Nonnull String expression) {
        this.expression = expression;
    }

    @Nonnull
    @Column(nullable = false)
    public String getRoutingType() {
        return routingType;
    }

    public void setRoutingType(@Nonnull String routingType) {
        this.routingType = routingType;
    }

    @Override
    public String toString() {
        return "RoutingExpressionEntity{" +
                "description='" + description + '\'' +
                ", expression='" + expression + '\'' +
                ", routingType='" + routingType + '\'' +
                '}';
    }

    public enum Type {
        PROJECT, SUBJECT, SESSION, AA;
    }
}

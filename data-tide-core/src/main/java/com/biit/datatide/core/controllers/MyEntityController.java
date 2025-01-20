package com.biit.datatide.core.controllers;


import com.biit.datatide.core.converters.MyEntityConverter;
import com.biit.datatide.core.converters.models.MyEntityConverterRequest;
import com.biit.datatide.core.exceptions.MyEntityNotFoundException;
import com.biit.datatide.core.kafka.MyEntityEventSender;
import com.biit.datatide.core.providers.MyEntityProvider;
import com.biit.datatide.core.models.MyEntityDTO;
import com.biit.datatide.persistence.entities.MyEntity;
import com.biit.datatide.persistence.repositories.MyEntityRepository;
import com.biit.kafka.controllers.KafkaElementController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class MyEntityController extends KafkaElementController<MyEntity, Long, MyEntityDTO, MyEntityRepository,
        MyEntityProvider, MyEntityConverterRequest, MyEntityConverter> {

    @Autowired
    protected MyEntityController(MyEntityProvider provider, MyEntityConverter converter, MyEntityEventSender eventSender) {
        super(provider, converter, eventSender);
    }

    @Override
    protected MyEntityConverterRequest createConverterRequest(MyEntity myEntity) {
        return new MyEntityConverterRequest(myEntity);
    }

    public MyEntityDTO getByName(String name) {
        return getConverter().convert(new MyEntityConverterRequest(getProvider().findByName(name).orElseThrow(() ->
                new MyEntityNotFoundException(this.getClass(),
                        "No MyEntity with name '" + name + "' found on the system."))));
    }
}

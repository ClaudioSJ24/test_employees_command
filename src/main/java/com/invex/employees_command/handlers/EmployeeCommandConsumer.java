package com.invex.employees_command.handlers;

import com.invex.employees_command.models.dto.Command;
import com.invex.employees_command.models.dto.EmployeeDto;
import com.invex.employees_command.models.dto.Reply;
import com.invex.employees_command.models.enums.ReplyStatus;
import com.invex.employees_command.services.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;

import java.util.function.Function;

/**
 * Handlers that retrieve data from Kafka
 */

@Configuration
public class EmployeeCommandConsumer {

    private final EmployeeService employeeService;

    private final Logger logger = LoggerFactory.getLogger(EmployeeCommandConsumer.class);


    public EmployeeCommandConsumer(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Bean
    public Function<Message<Command<EmployeeDto>>, Message<Reply<Object>>> handleCommands(){

        return message -> {

            String correlationId = message.getHeaders().get("correlationId").toString();
            logger.info("correlationId={}", correlationId);

            if (correlationId == null || correlationId.isBlank()) {
                return MessageBuilder.withPayload(new Reply<>(ReplyStatus.ERROR, "Missing correlationId", null))
                        .build();
            }

            Command<EmployeeDto> employeeDtoCommand = message.getPayload();

            Reply<Object> reply = switch (employeeDtoCommand.type()){
                case CREATE -> {
                    if (employeeDtoCommand.body() == null){
                        logger.warn("employeeDtoCommand.body is null");
                        yield  new Reply<>(ReplyStatus.ERROR, "Create empty body", null);
                    }else {
                        EmployeeDto employeeDtoSave = this.employeeService.create(employeeDtoCommand.body());
                        logger.info("Employee created ={}", employeeDtoSave.toString());
                        yield  new Reply<>(ReplyStatus.SUCCESS, "Employee created", employeeDtoSave);
                    }
                }
                case PUT -> {

                    if (employeeDtoCommand.body() == null || employeeDtoCommand.id() == null) {
                        logger.warn("Id and body is null");
                        yield  new Reply<>(ReplyStatus.ERROR, "Id and body is empty", null);
                    }else {
                        EmployeeDto employeeDto = this.employeeService.update(employeeDtoCommand.id(), employeeDtoCommand.body());
                        if (employeeDto != null) {
                            logger.info("Update employee = {}", employeeDto.toString());
                            yield new Reply<>(ReplyStatus.SUCCESS, "Update employee", employeeDto);

                        } else {
                            logger.info("Employee not found, null dto");
                            yield new Reply<>(ReplyStatus.ERROR, "Employee not found", null);
                        }
                    }
                }
                case GET_ID -> {

                    if (employeeDtoCommand.id() == null) {
                        logger.warn("employeeDtoCommand.id is null");
                        yield  new Reply<>(ReplyStatus.ERROR, "Id is empty", null);
                    }else {

                        EmployeeDto employeeDto = this.employeeService.getById(employeeDtoCommand.id());
                        logger.info("Reading employee by id");
                        yield (employeeDto == null) ?
                                new Reply<>(ReplyStatus.ERROR, "Employee not found", null) :
                                new Reply<>(ReplyStatus.SUCCESS, "Read employee name", employeeDto);
                    }
                }
                case GET_ALL -> {

                    logger.info("Find all employees");
                    yield  new Reply<>(ReplyStatus.SUCCESS, "Find all employees", this.employeeService.getAll());

                }
                case DELETE -> {

                    if (employeeDtoCommand.id() == null) {
                        logger.warn("Id is empty");
                        yield  new Reply<>(ReplyStatus.ERROR, "Id is empty", null);

                    }else {
                        boolean result = this.employeeService.deleteById(employeeDtoCommand.id());
                        logger.info("Deleting employee");
                        yield (result) ? new Reply<>(ReplyStatus.SUCCESS, "Deleting employee", "deleted") :
                                new Reply<>(ReplyStatus.ERROR, "Employee not found", null);
                    }
                }
                default ->
                {
                    logger.warn("Invalid employeeDtoCommand type={}", employeeDtoCommand.type());
                    yield  new Reply<>(ReplyStatus.ERROR, "Unknown employeeDtoCommand type", null);
                }
            };

            return  MessageBuilder.withPayload(reply)
                    .setHeader("correlationId", correlationId)
                    .build();

        };
    }


}

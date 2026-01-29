package {{PACKAGE}};

import com.cathaybk.cubeapp.channel.base.ChannelBaseTask;
import com.cathaybk.cubeapp.channel.base.controller.TaskController;
import com.cathaybk.cubeapp.channel.base.exception.ActionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@TaskController(path = "/{{TXNCODE}}/{{STEP}}", tagName = "{{TXNCODE}}_{{STEP}}", description = "{{DESCRIPTION}}")
public class {{TXNCODE}}_{{STEP}} extends ChannelBaseTask<{{TXNCODE}}_{{STEP}}_Rq, {{TXNCODE}}_{{STEP}}_Rs> {

    // Inject services/ports as final fields
    // private final SomeDomainService someDomainService;
    // private final SomePort somePort;
    // private final UserService userService;

    @Override
    public void validate({{TXNCODE}}_{{STEP}}_Rq rq, Map<String, String> errorFieldMap) throws ActionException {
        // Put field errors into errorFieldMap, or throw ActionException for hard failures.
        // Do not perform IO or external calls here.
    }

    @Override
    public {{TXNCODE}}_{{STEP}}_Rs handle({{TXNCODE}}_{{STEP}}_Rq rq) throws ActionException {
        // Orchestrate service/port calls and build minimal RS for frontend.
        // Keep business logic in services/ports; format display strings separately.
        {{TXNCODE}}_{{STEP}}_Rs rs = new {{TXNCODE}}_{{STEP}}_Rs();
        return rs;
    }

    @Override
    public Class<{{TXNCODE}}_{{STEP}}_Rq> getRqDataType() {
        return {{TXNCODE}}_{{STEP}}_Rq.class;
    }

    @Override
    public Class<{{TXNCODE}}_{{STEP}}_Rs> getRsDataType() {
        return {{TXNCODE}}_{{STEP}}_Rs.class;
    }
}

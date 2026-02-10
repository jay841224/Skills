package {{PACKAGE}};

import com.cathaybk.cubeapp.channel.base.ChannelBaseTask;
import com.cathaybk.cubeapp.channel.base.controller.TaskController;
import com.cathaybk.cubeapp.channel.base.exception.ActionException;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
@TaskController(path = "/{{TXNCODE}}/{{STEP}}", tagName = "{{TXNCODE}}_{{STEP}}", description = "{{DESCRIPTION}}")
public class {{TXNCODE}}_{{STEP}} extends ChannelBaseTask<{{TXNCODE}}_{{STEP}}_Rq, {{TXNCODE}}_{{STEP}}_Rs> {

    @Override
    public void validate({{TXNCODE}}_{{STEP}}_Rq rq, Map<String, String> errorFieldMap) throws ActionException {
    }

    @Override
    public {{TXNCODE}}_{{STEP}}_Rs handle({{TXNCODE}}_{{STEP}}_Rq rq) throws ActionException {
        return new {{TXNCODE}}_{{STEP}}_Rs();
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

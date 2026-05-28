package tw.gov.nia.entryappqueryws.webservice;

import java.util.concurrent.Callable;
import org.apache.log4j.Logger;
import app.ape.task.SingleApe;
import app.util.AppServerUtil;
import inspector.online.domain.AppFlightPsgRequest;
import inspector.online.domain.AppFlightPsgResponse;
import inspector.online.service.RequestProcessor;

public class APPOutSenderCallable implements Callable<AppFlightPsgResponse> {
	private static final Logger logger = Logger.getLogger(SingleApe.class);
	private RequestProcessor sender = null;
	private AppFlightPsgRequest flightPsgRequest = null;
	private AppFlightPsgResponse flightPsgResponse = null ;

	public APPOutSenderCallable(RequestProcessor sender, AppFlightPsgRequest flightPsgRequest) {
		this.sender = sender;
		this.flightPsgRequest = flightPsgRequest;
	}

	@Override
	public AppFlightPsgResponse call() throws Exception {
		logger.info("檢查傳入資訊flightPsgRequest:"+AppServerUtil.Object2Json(this.flightPsgRequest));
		try {
			Object response = sender.process(this.flightPsgRequest);
			flightPsgResponse = (AppFlightPsgResponse) response;
		} catch (Exception e) {
			logger.error("APPOutSenderCallable.call() error:"+e.getMessage());
		}
		return flightPsgResponse;
	}

}

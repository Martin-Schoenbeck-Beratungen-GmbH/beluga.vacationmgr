package de.schoenbeck.vacationmgr.webui;

import org.adempiere.webui.factory.IFormFactory;
import org.adempiere.webui.panel.ADForm;
import org.osgi.service.component.annotations.Component;

@Component(
	property = {"service.ranking:Integer=100"},
	service = IFormFactory.class,
	immediate = true
)
public class VacationFormFactory implements IFormFactory {

	@Override
	public ADForm newFormInstance(String formName) {
		switch (formName) {
		case "de.schoenbeck.vacationmgr.webui.VacationCalendarFormController":
		case VacationCalendarFormController.FORM_KEY: return new VacationCalendarFormController().getForm();
		}
		
		return null;
	}
}

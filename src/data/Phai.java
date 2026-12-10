package data;

import real.cmd.SkillTemplate;


public class Phai {
	
	public static Phai[] arr;
	public int classId;
	public int sysId;
	public int iconId;
	public String name;
	public SkillTemplate[] skillTemplates;
	
	public SkillTemplate getSkillTemplate(int skillTemplateId){
		for (int i = 0; i < skillTemplates.length; i++) {
			if(skillTemplates[i].id == skillTemplateId)
				return skillTemplates[i];
		}
		return null;
	}
}

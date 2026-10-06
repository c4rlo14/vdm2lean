package vdm2lean.ln.modules;

import com.fujitsu.vdmj.mapper.MappedList;
import com.fujitsu.vdmj.tc.modules.TCModule;
import com.fujitsu.vdmj.tc.modules.TCModuleList;

import vdm2lean.ln.LNNode;


public class LNModuleList extends MappedList<TCModule, LNModule>
{
	public LNModuleList()
	{
		super();
	}

	public LNModuleList(TCModuleList from) throws Exception
	{
		super(LNNode.MAPPINGS, from);
	}
}

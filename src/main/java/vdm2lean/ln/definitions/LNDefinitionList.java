package vdm2lean.ln.definitions;

import com.fujitsu.vdmj.mapper.MappedList;
import com.fujitsu.vdmj.tc.definitions.TCDefinition;
import com.fujitsu.vdmj.tc.definitions.TCDefinitionList;
import vdm2lean.ln.LNNode;

public class LNDefinitionList extends MappedList<TCDefinition, LNDefinition>
{
    private static final long serialVersionUID = 1L;

    public LNDefinitionList()
    {
        super();
    }

    public LNDefinitionList(TCDefinitionList from) throws Exception
    {
        super(LNNode.MAPPINGS, from);
    }
}

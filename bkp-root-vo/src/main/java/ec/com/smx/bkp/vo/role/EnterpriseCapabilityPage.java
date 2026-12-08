package ec.com.smx.bkp.vo.role;

import java.util.List;

public record EnterpriseCapabilityPage(List<EnterpriseCapabilityResponse> items, int page, int size, boolean hasNext) {
    public EnterpriseCapabilityPage { items = List.copyOf(items); }
}

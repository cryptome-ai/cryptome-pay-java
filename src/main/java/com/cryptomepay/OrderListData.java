package com.cryptomepay;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Order list data from list orders response.
 */
public class OrderListData {

    private List<OrderData> list;

    private int total;

    private int page;

    @SerializedName("page_size")
    private int pageSize;

    public List<OrderData> getList() {
        return list;
    }

    public void setList(List<OrderData> list) {
        this.list = list;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}

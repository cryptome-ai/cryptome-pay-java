package com.cryptomepay;

/**
 * Parameters for listing orders.
 */
public class ListOrdersParams {

    private int page = 1;
    private int pageSize = 20;
    private Integer status;
    private String chainType;
    private String startDate;
    private String endDate;

    public ListOrdersParams() {
    }

    public int getPage() {
        return page;
    }

    public ListOrdersParams setPage(int page) {
        this.page = page;
        return this;
    }

    public int getPageSize() {
        return pageSize;
    }

    public ListOrdersParams setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    public Integer getStatus() {
        return status;
    }

    public ListOrdersParams setStatus(Integer status) {
        this.status = status;
        return this;
    }

    public String getChainType() {
        return chainType;
    }

    public ListOrdersParams setChainType(String chainType) {
        this.chainType = chainType;
        return this;
    }

    public String getStartDate() {
        return startDate;
    }

    public ListOrdersParams setStartDate(String startDate) {
        this.startDate = startDate;
        return this;
    }

    public String getEndDate() {
        return endDate;
    }

    public ListOrdersParams setEndDate(String endDate) {
        this.endDate = endDate;
        return this;
    }
}

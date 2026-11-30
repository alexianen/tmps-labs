package model;

import output.Output;

import java.util.List;

/**
 * Strategy pattern: the "strategy" interface.
 * Each implementation is one interchangeable way of printing the company's businesses.
 */
public interface ReportStrategy {
    void print(List<Business> businesses, Output output);
}

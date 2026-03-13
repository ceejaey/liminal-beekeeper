package net.atlassian.jira.api.model;

import java.util.Date;

public class Sprint {
        private int id;
        private String self;
        private String state;
        private String name;
        private Date startDate;
        private Date endDate;
        private Date createdDate;
        private int originBoardId;
        private String goal;

        // Getters and setters
        public int getId() {
            return id;
        }
        public void setId(int id) {
            this.id = id;
        }
        public String getSelf() {
            return self;
        }
        public void setSelf(String self) {
            this.self = self;
        }
        public String getState() {
            return state;
        }
        public void setState(String state) {
            this.state = state;
        }
        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }
        public Date getStartDate() {
            return startDate;
        }
        public void setStartDate(Date startDate) {
            this.startDate = startDate;
        }
        public Date getEndDate() {
            return endDate;
        }
        public void setEndDate(Date endDate) {
            this.endDate = endDate;
        }
        public Date getCreatedDate() {
            return createdDate;
        }
        public void setCreatedDate(Date createdDate) {
            this.createdDate = createdDate;
        }
        public int getOriginBoardId() {
            return originBoardId;
        }
        public void setOriginBoardId(int originBoardId) {
            this.originBoardId = originBoardId;
        }
        public String getGoal() {
            return goal;
        }
        public void setGoal(String goal) {
            this.goal = goal;
        }

        public String toString() {
            return this.getName();
        }
}
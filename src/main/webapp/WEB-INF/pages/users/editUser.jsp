<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<t:pageTemplate pageTitle="Edit User">
  <h1>Edit User</h1>
  <form class="needs-validation" novalidate method="POST" action="${pageContext.request.contextPath}/EditUser">
    <div class="row">
      <div class="col-md-6 mb-3">
        <label for="username">Username</label>
        <input type="text" class="form-control" id="username" name="username" placeholder="" value="${user.username}" required>
        <div class="invalid-feedback">
          Username is required.
        </div>
      </div>
    </div>
    <div class="row">
      <div class="col-md-6 mb-3">
        <label for="email">Email</label>
        <input type="email" class="form-control" id="email" name="email" placeholder="" value="${user.email}" required>
        <div class="invalid-feedback">
          A valid email is required.
        </div>
      </div>
    </div>
    <div class="row">
      <div class="col-md-6 mb-3">
        <label for="password">Password</label>
        <input type="password" class="form-control" id="password" name="password" placeholder="Leave empty to keep the current password" value="">
      </div>
    </div>
    <div class="row">
      <div class="col-md-6 mb-3">
        <label for="user_groups">Groups</label>
        <select class="form-select" id="user_groups" name="user_groups" multiple>
          <c:forEach var="userGroup" items="${userGroups}">
            <c:set var="isSelected" value="false" />
            <c:forEach var="selectedUserGroup" items="${selectedUserGroups}">
              <c:if test="${selectedUserGroup eq userGroup}">
                <c:set var="isSelected" value="true" />
              </c:if>
            </c:forEach>
            <option value="${userGroup}" ${isSelected ? 'selected' : ''}>${userGroup}</option>
          </c:forEach>
        </select>
      </div>
    </div>
    <input type="hidden" name="user_id" value="${user.id}" />
    <hr class="mb-4">
    <button class="w-100 btn btn-primary btn-lg" type="submit">Save</button>
  </form>
</t:pageTemplate>

context('login', () => {
    let msgText = 'msg' + new Date().getTime();

    it('login', () => {
        cy.loginAdmin();
    })

});
